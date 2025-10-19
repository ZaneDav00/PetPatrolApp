package com.example.petpatrol.ui.item

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.*
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.petpatrol.R
import com.example.petpatrol.databinding.FragmentPetItemBinding
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.UUID

/**
 * PetPatrol — PetItemFragment
 * Shared create/edit UI for a sighting: date picker, spinners, GPS, photo, share, delete.
 */
class PetItemFragment : Fragment(R.layout.fragment_pet_item) {

    private var _b: FragmentPetItemBinding? = null
    private val b get() = _b!!
    private val vm: PetItemViewModel by viewModels()
    private val flp by lazy { LocationServices.getFusedLocationProviderClient(requireContext()) }
    private var photoUri: Uri? = null

    private fun hasFineLocation() =
        ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    // Request location then capture
    private val perms = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted[Manifest.permission.ACCESS_FINE_LOCATION] == true) captureLocation()
    }

    // Lazy request for camera permission
    private val cameraPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) b.takePhotoButton.performClick()
        else Toast.makeText(requireContext(), "Camera permission required", Toast.LENGTH_SHORT).show()
    }

    // Take a photo to a FileProvider URI
    private val takePicture = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUri != null) {
            val uri = photoUri!!
            vm.update { it.copy(photoUri = uri.toString()) }
            lifecycleScope.launch { vm.save() }
            b.photoThumb.setImageURI(uri)
        } else {
            photoUri = null // cleanup if cancelled
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentPetItemBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Spinners
        b.speciesSpinner.adapter = ArrayAdapter.createFromResource(
            requireContext(), R.array.species_options, android.R.layout.simple_spinner_dropdown_item
        )
        b.statusSpinner.adapter = ArrayAdapter.createFromResource(
            requireContext(), R.array.status_options, android.R.layout.simple_spinner_dropdown_item
        )

        // Observe the entry and populate UI. Detach text watchers to avoid loops while setting text.
        vm.entry.observe(viewLifecycleOwner) { e ->
            detachInputListeners()
            if (b.titleInput.text.toString() != e.title) b.titleInput.setText(e.title)
            if (b.addressInput.text.toString() != e.address) b.addressInput.setText(e.address)
            if (b.breedInput.text.toString() != e.breed) b.breedInput.setText(e.breed)
            if (b.markingsInput.text.toString() != e.markings) b.markingsInput.setText(e.markings)

            b.dateButton.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(e.date))
            b.gpsText.text = if (e.latitude != null) "GPS: ${e.latitude}, ${e.longitude}" else "GPS: (none)"
            e.photoUri?.let { uri -> b.photoThumb.setImageURI(Uri.parse(uri)) }

            // Set spinners from model
            (b.speciesSpinner.adapter as? ArrayAdapter<*>)?.let { ad ->
                val idx = (0 until ad.count).firstOrNull { ad.getItem(it)?.toString() == e.species }
                if (idx != null) b.speciesSpinner.setSelection(idx)
            }
            (b.statusSpinner.adapter as? ArrayAdapter<*>)?.let { ad ->
                val idx = (0 until ad.count).firstOrNull { ad.getItem(it)?.toString() == e.status }
                if (idx != null) b.statusSpinner.setSelection(idx)
            }

            // Show Delete only if editing an existing entry
            b.deleteButton.visibility = if (arguments?.getString("entryId") != null) View.VISIBLE else View.GONE
            attachInputListeners()
        }

        // Load-or-new
        arguments?.getString("entryId")?.let { vm.load(UUID.fromString(it)) }

        // Date picker
        b.dateButton.setOnClickListener {
            val cal = Calendar.getInstance().apply { timeInMillis = vm.entry.value!!.date }
            DatePickerDialog(requireContext(), { _, y, m, d ->
                vm.update { it.copy(date = GregorianCalendar(y, m, d).timeInMillis) }
            }, cal[Calendar.YEAR], cal[Calendar.MONTH], cal[Calendar.DAY_OF_MONTH]).show()
        }

        // Spinner selections update model
        b.speciesSpinner.setOnItemSelectedListenerCompat { value -> vm.update { it.copy(species = value) } }
        b.statusSpinner.setOnItemSelectedListenerCompat { value -> vm.update { it.copy(status = value) } }

        // GPS capture and map
        b.getGpsButton.setOnClickListener {
            perms.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
        }
        b.showMapButton.setOnClickListener {
            vm.entry.value?.let { e ->
                if (e.latitude != null && e.longitude != null) {
                    startActivity(Intent(requireContext(), MapActivity::class.java).apply {
                        putExtra("lat", e.latitude!!)
                        putExtra("lon", e.longitude!!)
                        putExtra("title", e.title)
                    })
                } else {
                    Toast.makeText(requireContext(), "No GPS recorded yet", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Photo capture (FileProvider → TakePicture)
        b.takePhotoButton.setOnClickListener {
            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) {
                val file = File.createTempFile(
                    "pet_${System.currentTimeMillis()}_", ".jpg",
                    requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                )
                photoUri = FileProvider.getUriForFile(
                    requireContext(), "${requireContext().packageName}.fileprovider", file
                )
                takePicture.launch(photoUri)
            } else {
                cameraPerm.launch(Manifest.permission.CAMERA)
            }
        }

        // Tap thumbnail to zoom
        b.photoThumb.setOnClickListener {
            vm.entry.value?.photoUri?.let { uri ->
                ImageZoomDialogFragment.new(uri).show(parentFragmentManager, "zoom")
            }
        }

        // Share summary
        b.shareButton.setOnClickListener {
            val e = vm.entry.value!!
            val whenStr = SimpleDateFormat("HH:mm 'on' d MMM yyyy", Locale.getDefault()).format(Date(e.date))
            val gps = if (e.latitude != null) "GPS recorded (${e.latitude}, ${e.longitude})" else "GPS not recorded"
            val msg = "At $whenStr, I saw ${e.title} at ${e.address}. " +
                    "Species: ${e.species}; Breed: ${e.breed}; Markings: ${e.markings}. " +
                    "Status: ${e.status}. $gps"
            startActivity(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, msg)
            })
        }

        // Delete
        b.deleteButton.setOnClickListener {
            lifecycleScope.launch {
                vm.delete()
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    // --- Text watchers (avoid feedback loops while setting text) ---
    private var titleWatcher: android.text.TextWatcher? = null
    private var addressWatcher: android.text.TextWatcher? = null
    private var breedWatcher: android.text.TextWatcher? = null
    private var markingsWatcher: android.text.TextWatcher? = null

    private fun attachInputListeners() {
        titleWatcher = b.titleInput.doAfterTextChanged { t -> vm.update { e -> e.copy(title = t?.toString().orEmpty()) } }
        addressWatcher = b.addressInput.doAfterTextChanged { t -> vm.update { e -> e.copy(address = t?.toString().orEmpty()) } }
        breedWatcher = b.breedInput.doAfterTextChanged { t -> vm.update { e -> e.copy(breed = t?.toString().orEmpty()) } }
        markingsWatcher = b.markingsInput.doAfterTextChanged { t -> vm.update { e -> e.copy(markings = t?.toString().orEmpty()) } }
    }
    private fun detachInputListeners() {
        titleWatcher?.let { b.titleInput.removeTextChangedListener(it) }
        addressWatcher?.let { b.addressInput.removeTextChangedListener(it) }
        breedWatcher?.let { b.breedInput.removeTextChangedListener(it) }
        markingsWatcher?.let { b.markingsInput.removeTextChangedListener(it) }
    }

    private fun captureLocation() {
        if (!hasFineLocation()) return
        flp.lastLocation.addOnSuccessListener { loc ->
            loc?.let {
                vm.update { it.copy(latitude = loc.latitude, longitude = loc.longitude) }
                lifecycleScope.launch { vm.save() }
                b.gpsText.text = "GPS: ${loc.latitude}, ${loc.longitude}"
            }
        }
    }

    override fun onPause() {
        super.onPause()
        vm.save() // Persist on leave (spec requirement)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}

/** Tiny helper to keep spinner code tidy. */
private fun android.widget.Spinner.setOnItemSelectedListenerCompat(onValue: (String) -> Unit) {
    onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>, view: View?, pos: Int, id: Long) {
            onValue(parent.getItemAtPosition(pos).toString())
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
    }
}

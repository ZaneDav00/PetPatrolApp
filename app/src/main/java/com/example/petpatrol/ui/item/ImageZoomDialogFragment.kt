package com.example.petpatrol.ui.item

import android.app.Dialog
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment

/**
 * PetPatrol — ImageZoomDialogFragment
 * Dialog to show a zoomed version of the photo when tapped.
 */
class ImageZoomDialogFragment : DialogFragment() {
    companion object {
        fun new(uri: String) = ImageZoomDialogFragment().apply { arguments = bundleOf("uri" to uri) }
    }
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val iv = ImageView(requireContext()).apply {
            adjustViewBounds = true
            setImageURI(Uri.parse(requireArguments().getString("uri")))
        }
        return AlertDialog.Builder(requireContext()).setView(iv).create()
    }
}


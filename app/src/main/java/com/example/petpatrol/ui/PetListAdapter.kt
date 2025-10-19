package com.example.petpatrol.ui
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.petpatrol.data.PetEntry
import com.example.petpatrol.databinding.ListItemPetBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


/**
 * PetPatrol — PetListAdapter
 * Purpose: RecyclerView adapter for the List UI, rendering title, date, address
 * and routing clicks to open the Item UI.
 */
class PetListAdapter(private val onClick: (PetEntry) -> Unit)
    : ListAdapter<PetEntry, PetListAdapter.VH>(diff) {


    companion object {
        val diff = object : DiffUtil.ItemCallback<PetEntry>() {
            override fun areItemsTheSame(a: PetEntry, b: PetEntry) = a.id == b.id
            override fun areContentsTheSame(a: PetEntry, b: PetEntry) = a == b
        }
    }


    class VH(val b: ListItemPetBinding) : RecyclerView.ViewHolder(b.root)


    override fun onCreateViewHolder(p: ViewGroup, vt: Int) =
        VH(ListItemPetBinding.inflate(LayoutInflater.from(p.context), p, false))


    override fun onBindViewHolder(h: VH, pos: Int) {
        val e = getItem(pos)
        h.b.title.text = e.title
        h.b.address.text = e.address
// Format persisted epoch millis into display-friendly date/time
        h.b.date.text = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            .format(Date(e.date))
        h.itemView.setOnClickListener { onClick(e) }
    }
}

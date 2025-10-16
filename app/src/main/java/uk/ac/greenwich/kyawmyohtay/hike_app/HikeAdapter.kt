package uk.ac.greenwich.kyawmyohtay.hike_app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HikeAdapter(
    private val hikeList: MutableList<Hike>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<HikeAdapter.HikeViewHolder>() {

    interface OnItemClickListener {
        fun onEdit(hike: Hike)
        fun onDelete(hike: Hike, position: Int)
        fun onViewObservations(hike: Hike)
    }

    class HikeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvHikeName)
        val tvLocation: TextView = itemView.findViewById(R.id.tvHikeLocation)
        val tvDate: TextView = itemView.findViewById(R.id.tvHikeDate)
        val tvDifficulty: TextView = itemView.findViewById(R.id.tvDifficulty)

        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
        val btnViewObs: Button = itemView.findViewById(R.id.btnViewObs)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HikeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_hike, parent, false)
        return HikeViewHolder(view)
    }

    override fun onBindViewHolder(holder: HikeViewHolder, position: Int) {
        val hike = hikeList[position]
        val context = holder.itemView.context

        // Populate row
        holder.tvName.text = hike.name
        holder.tvLocation.text = hike.location
        holder.tvDate.text = hike.date
        holder.tvDifficulty.text = hike.difficulty

        // Optional: alternate row background
        holder.itemView.setBackgroundColor(
            if (position % 2 == 0) context.getColor(R.color.white)
            else context.getColor(R.color.light_gray)
        )

        // Button actions
        holder.btnEdit.setOnClickListener { listener.onEdit(hike) }
        holder.btnDelete.setOnClickListener { listener.onDelete(hike, position) }
        holder.btnViewObs.setOnClickListener { listener.onViewObservations(hike) }
    }

    override fun getItemCount(): Int = hikeList.size
}

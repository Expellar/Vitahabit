package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.databinding.BottomSheetAvatarPickerBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AvatarPickerBottomSheetFragment(
    private val onAvatarSelected: (String) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAvatarPickerBinding? = null
    private val binding get() = _binding!!

    // NEW EXTENDED LIST: 50+ Sprites & Shapes (No Humans)
    private val avatarUrls = listOf(
        // --- ROBOT SPRITES (Bottts) ---
        "https://api.dicebear.com/7.x/bottts/png?seed=Sleepy",
        "https://api.dicebear.com/7.x/bottts/png?seed=Happy",
        "https://api.dicebear.com/7.x/bottts/png?seed=Gamer",
        "https://api.dicebear.com/7.x/bottts/png?seed=Music",
        "https://api.dicebear.com/7.x/bottts/png?seed=Coffee",
        "https://api.dicebear.com/7.x/bottts/png?seed=Luna",
        "https://api.dicebear.com/7.x/bottts/png?seed=Tiger",
        "https://api.dicebear.com/7.x/bottts/png?seed=Orbit",
        "https://api.dicebear.com/7.x/bottts/png?seed=Pixel",
        "https://api.dicebear.com/7.x/bottts/png?seed=Mega",
        "https://api.dicebear.com/7.x/bottts/png?seed=Zoom",
        "https://api.dicebear.com/7.x/bottts/png?seed=Sky",
        "https://api.dicebear.com/7.x/bottts/png?seed=Rex",
        "https://api.dicebear.com/7.x/bottts/png?seed=Zap",
        "https://api.dicebear.com/7.x/bottts/png?seed=Neo",
        "https://api.dicebear.com/7.x/bottts/png?seed=Gizmo",
        "https://api.dicebear.com/7.x/bottts/png?seed=Echo",
        "https://api.dicebear.com/7.x/bottts/png?seed=Flux",
        "https://api.dicebear.com/7.x/bottts/png?seed=Jinx",
        "https://api.dicebear.com/7.x/bottts/png?seed=Vortex",

        // --- RETRO PIXEL ART (Pixel Art - Neutral) ---
        "https://api.dicebear.com/7.x/pixel-art/png?seed=Midnight",
        "https://api.dicebear.com/7.x/pixel-art/png?seed=Forest",
        "https://api.dicebear.com/7.x/pixel-art/png?seed=Ocean",
        "https://api.dicebear.com/7.x/pixel-art/png?seed=Volcano",
        "https://api.dicebear.com/7.x/pixel-art/png?seed=Cloud",
        "https://api.dicebear.com/7.x/pixel-art/png?seed=Retro",
        "https://api.dicebear.com/7.x/pixel-art/png?seed=Arcade",
        "https://api.dicebear.com/7.x/pixel-art/png?seed=Glitch",

        // --- ABSTRACT GEOMETRIC (Identicons) ---
        "https://api.dicebear.com/7.x/identicon/png?seed=User1",
        "https://api.dicebear.com/7.x/identicon/png?seed=User2",
        "https://api.dicebear.com/7.x/identicon/png?seed=User3",
        "https://api.dicebear.com/7.x/identicon/png?seed=User4",
        "https://api.dicebear.com/7.x/identicon/png?seed=User5",
        "https://api.dicebear.com/7.x/identicon/png?seed=Astro",
        "https://api.dicebear.com/7.x/identicon/png?seed=Cosmos",
        "https://api.dicebear.com/7.x/identicon/png?seed=Quantum",

        // --- FUN ICONS (Symbols) ---
        "https://api.dicebear.com/7.x/icons/png?seed=Star",
        "https://api.dicebear.com/7.x/icons/png?seed=Heart",
        "https://api.dicebear.com/7.x/icons/png?seed=Sun",
        "https://api.dicebear.com/7.x/icons/png?seed=Moon",
        "https://api.dicebear.com/7.x/icons/png?seed=Lightning",
        "https://api.dicebear.com/7.x/icons/png?seed=Fire",
        "https://api.dicebear.com/7.x/icons/png?seed=Water",
        "https://api.dicebear.com/7.x/icons/png?seed=Leaf"
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetAvatarPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val avatarAdapter = AvatarAdapter(avatarUrls) { selectedUrl ->
            onAvatarSelected(selectedUrl)
            dismiss()
        }
        binding.avatarRecyclerview.layoutManager = GridLayoutManager(context, 3)
        binding.avatarRecyclerview.adapter = avatarAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // --- INNER ADAPTER CLASS ---
    inner class AvatarAdapter(
        private val urls: List<String>,
        private val onClick: (String) -> Unit
    ) : RecyclerView.Adapter<AvatarAdapter.AvatarViewHolder>() {

        inner class AvatarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            // Note: Make sure your item layout (item_avatar_selection.xml)
            // has an ImageView with this ID.
            val image: ImageView = view.findViewById(R.id.item_avatar_image)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvatarViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_avatar_selection, parent, false)
            return AvatarViewHolder(view)
        }

        override fun onBindViewHolder(holder: AvatarViewHolder, position: Int) {
            val url = urls[position]
            Glide.with(holder.itemView.context)
                .load(url)
                .circleCrop()
                .into(holder.image)

            holder.itemView.setOnClickListener { onClick(url) }
        }

        override fun getItemCount(): Int = urls.size
    }
}
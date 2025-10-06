package com.example.sleeptrackermealplan

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.request.target.ViewTarget
import com.example.sleeptrackermealplan.databinding.BottomSheetAvatarPickerBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AvatarPickerBottomSheetFragment(
    private val onAvatarSelected: (String) -> ViewTarget<ImageView?, Drawable?>
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAvatarPickerBinding? = null
    private val binding get() = _binding!!

    // A list of high-quality, stable avatar URLs
    private val avatarUrls = listOf(
        "https://images.pexels.com/photos/1036623/pexels-photo-1036623.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2",
        "https://images.pexels.com/photos/837358/pexels-photo-837358.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2",
        "https://images.pexels.com/photos/1559486/pexels-photo-1559486.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2",
        "https://images.pexels.com/photos/1239291/pexels-photo-1239291.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2",
        "https://images.pexels.com/photos/733872/pexels-photo-733872.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2"
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetAvatarPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val avatarAdapter = AvatarAdapter(avatarUrls) { selectedUrl ->
            onAvatarSelected(selectedUrl)
            dismiss() // Close the bottom sheet after selection
        }
        binding.avatarRecyclerview.layoutManager = GridLayoutManager(context, 3)
        binding.avatarRecyclerview.adapter = avatarAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


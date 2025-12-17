package com.example.tourplaceapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tourplaceapp.R;
import com.example.tourplaceapp.data.Place;

import java.util.List;

public class NearYouAdapter extends RecyclerView.Adapter<NearYouAdapter.ViewHolder> {

    private List<Place> places;
    private OnPlaceClickListener listener;
    private OnFavoriteClickListener favoriteClickListener;

    public interface OnPlaceClickListener {
        void onPlaceClick(Place place);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Place place, int position);
    }

    public NearYouAdapter(List<Place> places, OnPlaceClickListener listener) {
        this.places = places;
        this.listener = listener;
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.favoriteClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_near_you, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Place place = places.get(position);
        holder.bind(place);
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    public void updatePlaces(List<Place> newPlaces) {
        this.places = newPlaces;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPlaceImage;
        TextView tvPlaceName;
        TextView tvPlaceDescription;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPlaceImage = itemView.findViewById(R.id.iv_place_image);
            tvPlaceName = itemView.findViewById(R.id.tv_place_name);
            tvPlaceDescription = itemView.findViewById(R.id.tv_place_description);
        }

        void bind(Place place) {
            Glide.with(itemView.getContext())
                    .load(place.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(ivPlaceImage);

            tvPlaceName.setText(place.getName() != null ? place.getName() : place.getNameKh());
            
            // Use description, or default text
            String description = place.getDescription() != null && !place.getDescription().isEmpty()
                    ? place.getDescription() : "Discover amazing places and experiences.";
            tvPlaceDescription.setText(description);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPlaceClick(place);
                }
            });
        }
    }
}


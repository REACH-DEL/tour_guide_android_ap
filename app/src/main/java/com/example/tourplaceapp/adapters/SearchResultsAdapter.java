package com.example.tourplaceapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.data.Place;

import java.util.ArrayList;
import java.util.List;

public class SearchResultsAdapter extends RecyclerView.Adapter<SearchResultsAdapter.ViewHolder> {

    private List<Place> places;
    private OnPlaceClickListener listener;
    private OnDeleteClickListener deleteListener;
    private java.util.Set<String> placeIdsInHistory;

    public interface OnPlaceClickListener {
        void onPlaceClick(Place place);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Place place);
    }

    public SearchResultsAdapter(List<Place> places, OnPlaceClickListener listener, OnDeleteClickListener deleteListener) {
        this.places = places != null ? places : new ArrayList<>();
        this.listener = listener;
        this.deleteListener = deleteListener;
        this.placeIdsInHistory = new java.util.HashSet<>();
    }

    public void setPlaceIdsInHistory(java.util.Set<String> placeIdsInHistory) {
        this.placeIdsInHistory = placeIdsInHistory != null ? placeIdsInHistory : new java.util.HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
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
        this.places = newPlaces != null ? newPlaces : new ArrayList<>();
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlaceName;
        ImageView ivDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPlaceName = itemView.findViewById(R.id.tv_place_name);
            ivDelete = itemView.findViewById(R.id.iv_delete);
        }

        void bind(Place place) {
            tvPlaceName.setText(place.getName() != null ? place.getName() : place.getNameKh());
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPlaceClick(place);
                }
            });

            // Only show delete button if place is in search history
            boolean isInHistory = placeIdsInHistory.contains(place.getId());
            if (isInHistory) {
                ivDelete.setVisibility(View.VISIBLE);
                ivDelete.setOnClickListener(v -> {
                    if (deleteListener != null) {
                        deleteListener.onDeleteClick(place);
                    }
                });
            } else {
                ivDelete.setVisibility(View.GONE);
                ivDelete.setOnClickListener(null);
            }
        }
    }
}


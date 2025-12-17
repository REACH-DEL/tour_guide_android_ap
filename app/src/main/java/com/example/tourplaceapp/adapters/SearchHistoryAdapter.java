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
import com.example.tourplaceapp.api.models.SearchHistory;

import java.util.ArrayList;
import java.util.List;

public class SearchHistoryAdapter extends RecyclerView.Adapter<SearchHistoryAdapter.ViewHolder> {

    private List<SearchHistory> searchHistoryList;
    private OnSearchHistoryClickListener listener;

    public interface OnSearchHistoryClickListener {
        void onSearchHistoryClick(SearchHistory searchHistory);
        void onDeleteClick(SearchHistory searchHistory);
    }

    public SearchHistoryAdapter(List<SearchHistory> searchHistoryList, OnSearchHistoryClickListener listener) {
        this.searchHistoryList = searchHistoryList != null ? searchHistoryList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SearchHistory searchHistory = searchHistoryList.get(position);
        holder.bind(searchHistory);
    }

    @Override
    public int getItemCount() {
        return searchHistoryList.size();
    }

    public void updateSearchHistory(List<SearchHistory> newList) {
        this.searchHistoryList = newList != null ? newList : new ArrayList<>();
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

        void bind(SearchHistory searchHistory) {
            tvPlaceName.setText(searchHistory.getPlaceName());
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSearchHistoryClick(searchHistory);
                }
            });
            
            ivDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(searchHistory);
                }
            });
        }
    }
}


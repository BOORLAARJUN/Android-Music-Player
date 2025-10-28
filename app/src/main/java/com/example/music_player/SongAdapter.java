package com.example.music_player;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {
    public interface OnSongClickListener {
        void onSongSelected(Song song);
    }
    private Context context;
    private List<Song> songs;
    private OnSongClickListener listener;
    private int selectedPos = RecyclerView.NO_POSITION;

    public SongAdapter(Context context, List<Song> songs, OnSongClickListener listener) {
        this.context = context;
        this.songs = songs;
        this.listener = listener;
    }

    @NonNull
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.song_item, parent, false);
        return new SongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        Song song = songs.get(position);
        holder.title.setText(song.getTitle());
        holder.artist.setText(song.getArtist());
        // Album art loading requires more code; here use placeholder
        holder.image.setImageResource(R.drawable.ic_music_placeholder);

        holder.itemView.setSelected(selectedPos == position);

        holder.itemView.setOnClickListener(v -> {
            selectedPos = holder.getAdapterPosition();
            notifyDataSetChanged();
            listener.onSongSelected(song);
        });
    }

    @Override
    public int getItemCount() {
        return songs.size();
    }

    class SongViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, artist;
        SongViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.songImage);
            title = itemView.findViewById(R.id.songTitle);
            artist = itemView.findViewById(R.id.songArtist);
        }
    }
}

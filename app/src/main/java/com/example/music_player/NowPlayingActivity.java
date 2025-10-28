package com.example.music_player;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class NowPlayingActivity extends AppCompatActivity {
    private ImageButton forwardButton, backwardButton, pauseButton;
    private TextView songTitleView, songArtistView;
    private ImageView coverImageView;

    private ArrayList<Song> songList;
    private int currentIndex;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_now_playing);

        forwardButton = findViewById(R.id.forward);
        backwardButton = findViewById(R.id.backward);
        pauseButton = findViewById(R.id.pauseButton);
        songTitleView = findViewById(R.id.nowSongTitle);
        songArtistView = findViewById(R.id.nowSongArtist);
        coverImageView = findViewById(R.id.coverImage);

        songList = getIntent().getParcelableArrayListExtra("songList");
        currentIndex = getIntent().getIntExtra("index", 0);

        if (songList == null || songList.isEmpty()) {
            Toast.makeText(this, "No songs.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        playSongAtIndex(currentIndex);

        forwardButton.setOnClickListener(v -> {
            if (currentIndex < songList.size() - 1) {
                currentIndex++;
                playSongAtIndex(currentIndex);
            } else {
                Toast.makeText(this, "This is the last song.", Toast.LENGTH_SHORT).show();
            }
        });

        backwardButton.setOnClickListener(v -> {
            if (currentIndex > 0) {
                currentIndex--;
                playSongAtIndex(currentIndex);
            } else {
                Toast.makeText(this, "This is the first song.", Toast.LENGTH_SHORT).show();
            }
        });

        pauseButton.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    pauseButton.setImageResource(R.drawable.ic_play); // Set play icon
                } else {
                    mediaPlayer.start();
                    pauseButton.setImageResource(R.drawable.ic_pause); // Set pause icon
                }
            }
        });

        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                // move to the next song in your song list
                if (currentIndex < songList.size() - 1) {
                    currentIndex++;
                    playSongAtIndex(currentIndex); // your logic to start next song
                } else {
                    playSongAtIndex(0);

                }
            }
        });
    }

    private void playSongAtIndex(int idx) {
        Song song = songList.get(idx);
        songTitleView.setText(song.getTitle());
        songArtistView.setText(song.getArtist());
        coverImageView.setImageResource(R.drawable.ic_music_placeholder); // or use album art

        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(song.getPath());
            mediaPlayer.prepare();
            mediaPlayer.start();
            pauseButton.setImageResource(R.drawable.ic_pause);
        } catch (Exception e) {
            Toast.makeText(this, "Cannot play " + song.getTitle(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
    }
}


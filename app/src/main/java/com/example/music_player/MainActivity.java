package com.example.music_player;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;


public class MainActivity extends AppCompatActivity {
    private RecyclerView songRecyclerView;
    private final ArrayList<Song> songList = new ArrayList<>();

    private MediaPlayer mediaPlayer;

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        songRecyclerView = findViewById(R.id.songRecyclerView);


        // Permissions as before
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_MEDIA_AUDIO}, 1);
        } else {
            loadSongs();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadSongs();
        } else {
            Toast.makeText(this, "Storage permission required", Toast.LENGTH_SHORT).show();
        }
    }


    private void loadSongs() {
        songList.clear();
        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST
        };
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);

        if (cursor != null) {
            int dataIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DATA);
            int titleIdx = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE);
            int artistIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST);

            while (cursor.moveToNext()) {
                String path = cursor.getString(dataIdx);
                String title = cursor.getString(titleIdx);
                String artist = cursor.getString(artistIdx);

                if (path.endsWith(".mp3") || path.endsWith(".wav")) {
                    songList.add(new Song(title, artist, path));
                }
            }
            cursor.close();
        }

        SongAdapter adapter = new SongAdapter(this, songList, selectedSong -> {
            int selectedIndex = songList.indexOf(selectedSong);
            Intent intent = new Intent(MainActivity.this, NowPlayingActivity.class);
            intent.putExtra("title", selectedSong.getTitle());
            intent.putExtra("artist", selectedSong.getArtist());
            intent.putExtra("path", selectedSong.getPath());
            intent.putParcelableArrayListExtra("songList", songList); // songList is ArrayList<Song>
            intent.putExtra("index", selectedIndex);
            startActivity(intent);
        });
        songRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        songRecyclerView.setAdapter(adapter);
    }
}

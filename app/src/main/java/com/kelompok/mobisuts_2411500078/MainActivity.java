package com.kelompok.mobisuts_2411500078;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.kelompok.mobisuts_2411500078.adapter.PengumumanAdapter;
import com.kelompok.mobisuts_2411500078.api.ApiInterface;
import com.kelompok.mobisuts_2411500078.api.RetrofitClient;
import com.kelompok.mobisuts_2411500078.model.Pengumuman;
import com.kelompok.mobisuts_2411500078.ui.PendaftaranActivity;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private RecyclerView rvPengumuman;
    private PengumumanAdapter adapter;

    public DrawerLayout drawerLayout;
    public ActionBarDrawerToggle actionBarDrawerToggle;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        actionBarDrawerToggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(actionBarDrawerToggle);
        actionBarDrawerToggle.syncState();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        navigationView.setNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_pendaftaran) {
                // Buka halaman pendaftaran
                Intent intent = new Intent(MainActivity.this, PendaftaranActivity.class);
                startActivity(intent);

                // Tutup menu samping otomatis setelah diklik
                drawerLayout.closeDrawers();
                return true;
            }
            return false;
        });

        rvPengumuman = findViewById(R.id.rv_pengumuman);
        rvPengumuman.setLayoutManager(new LinearLayoutManager(this));

        ambilDataPengumuman();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (actionBarDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void ambilDataPengumuman() {
        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
        Call<List<Pengumuman>> call = apiInterface.getPengumuman();

        call.enqueue(new Callback<List<Pengumuman>>() {
            @Override
            public void onResponse(Call<List<Pengumuman>> call, Response<List<Pengumuman>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Pengumuman> list = response.body();
                    adapter = new PengumumanAdapter(list);
                    rvPengumuman.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Pengumuman>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                android.util.Log.e("API_ERROR", "Penyebab: ", t);
            }
        });
    }
}
package com.example.gujaratiturefalse.screens;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import com.example.gujaratiturefalse.R;
import com.example.gujaratiturefalse.adapter.HomeAdapter;
import com.example.gujaratiturefalse.databinding.ActivityHomeBinding;
import com.example.gujaratiturefalse.utils.CategoryRepository;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private FirebaseAuth firebaseAuth;
    private GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        initTopBar();
        initRecyclerView();
        initDrawer();

        binding.drawerLayout.addDrawerListener(new androidx.drawerlayout.widget.DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(View drawerView) {
                binding.navigationView.getMenu().setGroupCheckable(0, false, true);
            }
        });
    }

    /* ---------------- TOP BAR ---------------- */
    private void initTopBar() {
        // Change Back Arrow to Hamburger Menu
        binding.topBar.btnBack.setImageResource(R.drawable.ic_menu);
        binding.topBar.btnBack.setOnClickListener(v -> binding.drawerLayout.openDrawer(GravityCompat.START));
    }

    /* ---------------- DRAWER LOGIC ---------------- */
    private void initDrawer() {
        // Load User Data into Header
        View headerView = binding.navigationView.getHeaderView(0);
        TextView tvName = headerView.findViewById(R.id.tvHeaderName);
        TextView tvEmail = headerView.findViewById(R.id.tvHeaderEmail);

        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null) {
            tvName.setText(user.getDisplayName());
            tvEmail.setText(user.getEmail());
        }

        // Handle Menu Items
        binding.navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            item.setChecked(false);
            if (id == R.id.nav_home) {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_profile) {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.nav_leaderboard) {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                startActivity(new Intent(this, LeaderboardActivity.class));
            } else if (id == R.id.nav_logout) {
                logout();
            }

            return true;
        });
    }

    private void logout() {
        firebaseAuth.signOut();
        googleSignInClient.signOut().addOnCompleteListener(this, task -> {
            Intent intent = new Intent(this, SignInActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    /* ---------------- RECYCLER VIEW ---------------- */

    private void initRecyclerView() {
        binding.rvCategories.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvCategories.setHasFixedSize(true);

        CategoryRepository repository = new CategoryRepository();

        HomeAdapter adapter = new HomeAdapter(
                repository.getCategories(),
                category -> {
                    // Start Game with Category
                    System.out.println("DEBUG: Clicking Category: " + category.getName());
                    if (category.getName() == null) {
                        Toast.makeText(this, "Internal Error: Category Name is null", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent(this, GameActivity.class);
                    intent.putExtra("category_name", category.getName());
                    startActivity(intent);
                });

        binding.rvCategories.setAdapter(adapter);

        // Apply Layout Animation
        android.view.animation.LayoutAnimationController animation = android.view.animation.AnimationUtils
                .loadLayoutAnimation(this, R.anim.layout_animation_fall_down);
        binding.rvCategories.setLayoutAnimation(animation);
    }
}

package com.example.starbitedp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.firebase.FirebaseApp;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    Button logIn , signUp;
    ViewPager2 viewPager;

    Runnable autoSliderRunnable;
    Handler sliderHandler = new Handler(Looper.getMainLooper());

    int[] images = {R.drawable.welcome4 , R.drawable.welcome3};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        viewPager = findViewById(R.id.viewPager);
        logIn = findViewById(R.id.logInBtn);
        signUp = findViewById(R.id.signUpBtn);

        List<Integer> imageList = new ArrayList<>();
        for(int image: images){
            imageList.add(image);
        }

        ImageSliderAdapter adapter = new ImageSliderAdapter(images);
        viewPager.setAdapter(adapter);
        viewPager.setCurrentItem(Integer.MAX_VALUE / 2 , false);
        autoSliderRunnable = new Runnable() {
            @Override
            public void run() {
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1 , true);
                sliderHandler.postDelayed(this, 4000);
            }
        };

        sliderHandler.postDelayed(autoSliderRunnable , 4000);

        signUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this , SignUp.class);
                startActivity(intent);
            }
        });

        logIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(MainActivity.this,LogIn.class);
                startActivity(intent);
            }
        });
    }
}
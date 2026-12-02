package com.example.ict602_labassessment_reyhana;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.TextView;

public class AboutActivity extends AppCompatActivity {

    TextView tvWebsite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        tvWebsite = findViewById(R.id.tvWebsite);

        tvWebsite.setOnClickListener(v -> {
            android.content.Intent intent =
                    new android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(
                                    "https://github.com/2024666008/ICT602-CDCS2515A-NUR-REYHANA-MOHD-RAMZI-INDIVIDUAL-LAB-ASSIGNMENT"
                            )
                    );

            startActivity(intent);
        });
    }
}

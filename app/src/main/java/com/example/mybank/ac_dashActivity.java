package com.example.mybank;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ac_dashActivity extends AppCompatActivity {

    TextView nameTextView;
    TextView accountTextView;
    TextView balanceTextView;
    Button moneytransactionButton;
    Button logoutButton;
    DatabaseReference userAccountRef;
    ValueEventListener balanceListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ac_dash);

        nameTextView = findViewById(R.id.textView);
        accountTextView = findViewById(R.id.account);
        balanceTextView = findViewById(R.id.balance);
        moneytransactionButton = findViewById(R.id.moneytransaction);
        logoutButton = findViewById(R.id.logoutButton);

        // Retrieve the user data passed from MainActivity
        Intent intent = getIntent();
        String username = intent.getStringExtra("USER_NAME");
        String accountNumber = intent.getStringExtra("ACCOUNT_NUMBER");

        // Set the user data in the TextViews
        if (username != null) {
            nameTextView.setText("Welcome " + username);
        }
        if (accountNumber != null) {
            accountTextView.setText("Account_No : " + accountNumber);
            // Set up the real-time listener for the balance
            userAccountRef = FirebaseDatabase.getInstance().getReference("users").child(accountNumber);
            attachBalanceListener();
        }

        moneytransactionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ac_dashActivity.this, "Money Transaction", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ac_dashActivity.this, moneytransactionActivity.class);
                startActivity(intent);
            }

        });

        // Set up the logout button
        if (logoutButton != null) {
            logoutButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(ac_dashActivity.this, "Logout Successful", Toast.LENGTH_SHORT).show();

                    // Create an Intent to go back to the MainActivity
                    Intent intent = new Intent(ac_dashActivity.this, MainActivity.class);
                    // Clear the activity stack to prevent user from going back to the dashboard after logout
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
            });
        }
    }

    private void attachBalanceListener() {
        balanceListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Double balance = snapshot.child("balance").getValue(Double.class);
                    if(balance != null){
                        balanceTextView.setText(String.format("Balance : %.2f", balance));
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                 Toast.makeText(ac_dashActivity.this, "Failed to read balance.", Toast.LENGTH_SHORT).show();
            }
        };
        userAccountRef.addValueEventListener(balanceListener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Detach the listener when the activity is destroyed to prevent memory leaks
        if (userAccountRef != null && balanceListener != null) {
            userAccountRef.removeEventListener(balanceListener);
        }
    }
}

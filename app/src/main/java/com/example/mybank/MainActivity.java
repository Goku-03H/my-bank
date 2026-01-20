package com.example.mybank;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {
    FirebaseAuth mAuth;
    DatabaseReference database;
    EditText emailEditText;
    EditText passwordEditText;
    Button loginButton;
    ProgressBar loginprogressBar;
    TextView signupText;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase Authentication
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference("users");

        emailEditText = findViewById(R.id.email);
        passwordEditText = findViewById(R.id.password);
        loginButton = findViewById(R.id.loginButton);
        signupText = findViewById(R.id.signupText);
        loginprogressBar = findViewById(R.id.loginprogressBar);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loginprogressBar.setVisibility(View.VISIBLE);
                String email = String.valueOf(emailEditText.getText());
                String password = String.valueOf(passwordEditText.getText());

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    loginprogressBar.setVisibility(View.GONE);
                    return;
                }
                loginUser(email, password);
            }
        });

        signupText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(MainActivity.this, "Sign Up", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, registerActivity.class);
                startActivity(intent);
            }

        });
    }

    private void loginUser(String email, String password) {
        // Sign in with email and password
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        if (task.isSuccessful()) {
                            String uid = mAuth.getCurrentUser().getUid();
                            loadDashboard(uid);
                        } else {
                            loginprogressBar.setVisibility(View.GONE);
                            // If sign in fails, display a message to the user.
                            Toast.makeText(MainActivity.this, "Login failed.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void loadDashboard(String uid) {
        Query query = database.orderByChild("uid").equalTo(uid);
        query.addListenerForSingleValueEvent(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        loginprogressBar.setVisibility(View.GONE);
                        if (dataSnapshot.exists()) {
                            for(DataSnapshot snapshot : dataSnapshot.getChildren()){
                                //This will get the user data
                                users user = snapshot.getValue(users.class);

                                Toast.makeText(MainActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(MainActivity.this, ac_dashActivity.class);
                                intent.putExtra("USER_NAME", user.name);
                                intent.putExtra("ACCOUNT_NUMBER", user.accountNumber);
                                intent.putExtra("BALANCE", user.balance);
                                startActivity(intent);
                                finish();
                                return;
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "User data not found in database.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        loginprogressBar.setVisibility(View.GONE);
                        Toast.makeText(MainActivity.this, "Database read failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
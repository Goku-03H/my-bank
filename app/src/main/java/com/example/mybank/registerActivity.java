package com.example.mybank;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;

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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class registerActivity extends AppCompatActivity {
    FirebaseAuth mAuth;
    DatabaseReference database;
    EditText newemailEditText;
    EditText newpasswordEditText;
    EditText newnameEditText;
    EditText newbalanceEditText;
    Button signupButton;
    ProgressBar newprogressBar;
    TextView oldloginText;

    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_newuser);
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference("users");
        newemailEditText = findViewById(R.id.newemail);
        newpasswordEditText = findViewById(R.id.newpassword);
        newnameEditText = findViewById(R.id.newname);
        newbalanceEditText = findViewById(R.id.newbalance);
        signupButton = findViewById(R.id.signupButton);
        newprogressBar = findViewById(R.id.newprogressBar);
        oldloginText = findViewById(R.id.oldloginText);


        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                newprogressBar.setVisibility(View.VISIBLE);
                String email = String.valueOf(newemailEditText.getText());
                String password = String.valueOf(newpasswordEditText.getText());
                String name = String.valueOf(newnameEditText.getText());
                String balance = String.valueOf(newbalanceEditText.getText());

                if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(name) || TextUtils.isEmpty(balance)) {
                    Toast.makeText(registerActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (password.length() < 8) {
                    Toast.makeText(registerActivity.this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (balance.isEmpty()) {
                    Toast.makeText(registerActivity.this, "Balance must be at least 1", Toast.LENGTH_SHORT).show();
                    return;
                }
                registeruser(email, password, name, balance);
            }

            private void registeruser(String email, String password, String name, String balance) {

                // Create user with email and password
                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                                    if (firebaseUser != null) {
                                        String uid = firebaseUser.getUid();
                                        String accountNumber = AccountNumberUtil.generateAccountNumber();
                                        String hashedPassword = HashUtil.sha256(password);
                                        users user = new users(uid, accountNumber, name, email, hashedPassword, Double.parseDouble(balance));

                                        database.child(accountNumber).setValue(user).addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                newprogressBar.setVisibility(View.GONE);

                                                if (task.isSuccessful()) {
                                                    Toast.makeText(registerActivity.this, "Account created successfully! You can now login.", Toast.LENGTH_SHORT).show();
                                                    Intent intent = new Intent(registerActivity.this, MainActivity.class);
                                                    startActivity(intent);
                                                    finish();
                                                } else {
                                                    Toast.makeText(registerActivity.this, "Failed to save user data.", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });
                                    }
                                } else {
                                    // If sign in fails, display a message to the user.
                                    Toast.makeText(registerActivity.this, "Authentication failed: " + task.getException().getMessage(),
                                            Toast.LENGTH_LONG).show();
                                }
                            }
                        });
                }

            });
        oldloginText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(registerActivity.this, "Login", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(registerActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}

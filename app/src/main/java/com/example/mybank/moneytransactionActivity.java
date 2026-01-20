package com.example.mybank;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class moneytransactionActivity extends AppCompatActivity {
    TextView moneyTransTextview;
    EditText receviveraccountEditText;
    EditText receviverusernameEditText;
    EditText sendingamountEditText;
    Button submitbutton;
    DatabaseReference usersRef, txnRef;
    String senderUid;
    String senderAccount;
    double senderBalance;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moneytrans);

        moneyTransTextview = findViewById(R.id.MoneyTransaction);
        receviveraccountEditText = findViewById(R.id.senderaccount);
        receviverusernameEditText = findViewById(R.id.senderusername);
        sendingamountEditText = findViewById(R.id.sendingamount);
        submitbutton = findViewById(R.id.submitbutton);

        senderUid = FirebaseAuth.getInstance().getUid();

        usersRef = FirebaseDatabase.getInstance().getReference("users");
        txnRef = FirebaseDatabase.getInstance().getReference("transactions");

        // Disable button until sender's data is loaded
        submitbutton.setEnabled(false);
        loadSenderData();

        submitbutton.setOnClickListener(v -> processTransaction());
    }

    private void loadSenderData() {
        Query query = usersRef.orderByChild("uid").equalTo(senderUid);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    for(DataSnapshot userSnapshot : snapshot.getChildren()){
                        senderAccount = userSnapshot.child("accountNumber").getValue(String.class);
                        senderBalance = userSnapshot.child("balance").getValue(Double.class);
                        // Now that we have the data, enable the button
                        submitbutton.setEnabled(true);
                        return;
                    }
                }
                 Toast.makeText(moneytransactionActivity.this, "Failed to load your account data.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(moneytransactionActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void processTransaction(){
        String receiverAccount = receviveraccountEditText.getText().toString().trim();
        String receiverUsername = receviverusernameEditText.getText().toString().trim();
        String sendingAmountStr = sendingamountEditText.getText().toString().trim();

        if(receiverAccount.isEmpty() || receiverUsername.isEmpty() || sendingAmountStr.isEmpty()){
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(sendingAmountStr);

        if(amount <= 0){
            Toast.makeText(this, "Transaction amount must be positive", Toast.LENGTH_SHORT).show();
            return;
        }

        if(amount > senderBalance){
            Toast.makeText(this, "Insufficient balance", Toast.LENGTH_SHORT).show();
            return;
        }

        if(receiverAccount.equals(senderAccount)){
             Toast.makeText(this, "Cannot send money to yourself", Toast.LENGTH_SHORT).show();
            return;
        }

        usersRef.child(receiverAccount)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            Toast.makeText(moneytransactionActivity.this, "Receiver account not found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        users receiver = snapshot.getValue(users.class);
                        if(receiver == null || !receiver.name.equalsIgnoreCase(receiverUsername)){
                             Toast.makeText(moneytransactionActivity.this, "Receiver username does not match", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        performTransaction(receiverAccount, receiver.balance, amount);

                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(moneytransactionActivity.this, "Failed to load receiver data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void performTransaction(String receiverAccount, double receiverBalance, double amount) {

        double newSenderBalance = senderBalance - amount;
        double newReceiverBalance = receiverBalance + amount;

        Map<String, Object> updates = new HashMap<>();
        updates.put(senderAccount + "/balance", newSenderBalance);
        updates.put(receiverAccount + "/balance", newReceiverBalance);

        usersRef.updateChildren(updates).addOnCompleteListener(task -> {
            if(task.isSuccessful()){
                saveTransaction(receiverAccount, amount);
                Toast.makeText(moneytransactionActivity.this, "Transaction successful", Toast.LENGTH_SHORT).show();
                finish(); // Go back to the dashboard
            } else {
                Toast.makeText(moneytransactionActivity.this, "Transaction failed. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveTransaction(String receiverAccount, double amount) {
        String transactionId = txnRef.push().getKey();
        if(transactionId != null) {
            Transaction transaction = new Transaction(transactionId, senderAccount, receiverAccount, amount, System.currentTimeMillis());
            txnRef.child(senderAccount).setValue(transaction);
        }
    }
}
package com.example.starbitedp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class LogIn extends AppCompatActivity {

    private ImageView back;
    private TextInputEditText phoneInput;
    private Button getOtpBtn , logInBtn;
    private TextInputEditText[] otpFields = new TextInputEditText[6];

    private FirebaseAuth mAuth;
    private TextView resendOTP , phoneNumberTxt;
    private String verificationId, phoneNumber;
    private PhoneAuthProvider.ForceResendingToken resendingToken;
    private CountDownTimer countDownTimer;
    private String dpId;
    String vId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_log_in);

        mAuth = FirebaseAuth.getInstance();
        phoneInput = findViewById(R.id.phoneNumber);

        getOtpBtn = findViewById(R.id.getOtpBtn);

        otpFields[0] = findViewById(R.id.otp1);
        otpFields[1] = findViewById(R.id.otp2);
        otpFields[2] = findViewById(R.id.otp3);
        otpFields[3] = findViewById(R.id.otp4);
        otpFields[4] = findViewById(R.id.otp5);
        otpFields[5] = findViewById(R.id.otp6);

        logInBtn = findViewById(R.id.logInBtn);
        phoneNumberTxt = findViewById(R.id.title2);
        resendOTP = findViewById(R.id.title3);
        back = findViewById(R.id.back);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LogIn.this , MainActivity.class);
                startActivity(intent);
            }
        });

        getOtpBtn.setOnClickListener(new View.OnClickListener() {


            @Override
            public void onClick(View v) {

                phoneNumber = phoneInput.getText().toString().trim();

                if (TextUtils.isEmpty(phoneNumber) || phoneNumber.length() < 10 || !isValidIndianPhoneNumber(phoneNumber)) {
                    phoneInput.setError("Enter valid phone number");

                }else{
                    phoneNumberTxt.setText("+91"+phoneNumber);
                    checkPhoneNumberExists(phoneNumber);
                }

                logInBtn.setEnabled(true);

                // Disable Resend OTP initially and start countdown
                resendOTP.setEnabled(false);
                startResendTimer();
            }
        });

        setupOTPInput();

        logInBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verifyOTP();
            }
        });

        resendOTP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resendOTP();
            }
        });
    }

    // Check if phone number exists in Firestore
    private void checkPhoneNumberExists(String phoneNumber) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference restaurantRef = db.collection("DeliveryPartnerDetails");

        restaurantRef.whereEqualTo("PhoneNumber", phoneNumber)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            dpId = document.getId(); // Fetch dp ID
                            sendOTP("+91"+phoneNumber);
                            break;
                        }
                    } else {
                        Toast.makeText(getApplicationContext(), "Phone number not registered", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sendOTP(String phoneNumber) {
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(mAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        // Auto-retrieval case
                        signInWithCredential(credential);
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        Toast.makeText(getApplicationContext(), "Error:-  " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCodeSent(@NonNull String verificationId,
                                           @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        // Navigate to LoginActivity with verificationId
                        vId = verificationId;

                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Save restaurantId for global access
                SharedPreferences sharedPreferences = getSharedPreferences("DeliveryPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("dpId", dpId);
                editor.apply();

                Toast.makeText(getApplicationContext(), "Login Successful!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LogIn.this, HomeScreen.class));
                finish();
            } else {
                Toast.makeText(getApplicationContext(), "Login Failed!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupOTPInput() {
        for (int i = 0; i < 6; i++) {
            final int index = i;
            otpFields[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1 && index < otpFields.length - 1) {
                        otpFields[index + 1].requestFocus();
                    } else if (s.length() == 0 && index > 0) {
                        otpFields[index - 1].requestFocus();
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void verifyOTP() {
        String otp = otpFields[0].getText().toString() +
                otpFields[1].getText().toString() +
                otpFields[2].getText().toString() +
                otpFields[3].getText().toString() +
                otpFields[4].getText().toString() +
                otpFields[5].getText().toString();


        if (TextUtils.isEmpty(otp) || otp.length() < 6) {
            Toast.makeText(this, "Enter valid OTP", Toast.LENGTH_SHORT).show();
            return;
        }

        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(vId, otp);
        mAuth.signInWithCredential(credential).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Save restaurantId for global access
                SharedPreferences sharedPreferences = getSharedPreferences("DeliveryPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("dpId", dpId);
                editor.apply();

                Toast.makeText(getApplicationContext(), "Login Successful!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(getApplicationContext(), HomeScreen.class));
                finish();
            } else {
                Toast.makeText(getApplicationContext(), "Incorrect OTP!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resendOTP() {
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(mAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        signInWithCredential(credential);
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        Toast.makeText(getApplicationContext(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCodeSent(@NonNull String newVerificationId,
                                           @NonNull PhoneAuthProvider.ForceResendingToken newToken) {
                        verificationId = newVerificationId;
                        resendingToken = newToken;
                        Toast.makeText(getApplicationContext(), "OTP Resent!", Toast.LENGTH_SHORT).show();
                        startResendTimer();
                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void startResendTimer() {
        countDownTimer = new CountDownTimer(60000, 1000) {
            public void onTick(long millisUntilFinished) {
                resendOTP.setText("Resend OTP in " + millisUntilFinished / 1000 + "s");
            }

            public void onFinish() {
                resendOTP.setText("Resend OTP");
                resendOTP.setEnabled(true);
            }
        }.start();
    }

    private boolean isValidIndianPhoneNumber(String phoneNumber) {
        phoneNumber = phoneNumber.replaceAll("[\\s\\-]", ""); // Remove spaces or hyphens

        // If number starts with +91 or 91, remove it
        if (phoneNumber.startsWith("+91")) {
            phoneNumber = phoneNumber.substring(3);
        } else if (phoneNumber.startsWith("91")) {
            phoneNumber = phoneNumber.substring(2);
        }

        // Now check if it's exactly 10 digits and starts with 6-9
        return phoneNumber.matches("^[6-9]\\d{9}$");
    }
}
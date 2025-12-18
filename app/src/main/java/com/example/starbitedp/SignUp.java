package com.example.starbitedp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SignUp extends AppCompatActivity {

    TextInputEditText name , dateOfBirth , pNumber , eMail ,streetAddress;
    AutoCompleteTextView autoCompleteGender;
    AutoCompleteTextView state , city , area ;
    Button next ;
    FirebaseFirestore db;
    Map<String , String[]> stateToCities , cityToAreas;
    List<String> stateList;
    ImageView back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        db = FirebaseFirestore.getInstance();

        name = findViewById(R.id.dpName);
        autoCompleteGender = findViewById(R.id.autoCompleteGender);

        String[] genderOptions = {"Male", "Female", "Other"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                genderOptions
        );
        autoCompleteGender.setAdapter(genderAdapter);

        dateOfBirth = findViewById(R.id.dob);
        dateOfBirth.setOnClickListener(v -> showDatePickerDialog());

        pNumber = findViewById(R.id.phoneNumber);
        eMail = findViewById(R.id.email);

        state = findViewById(R.id.state);
        city = findViewById(R.id.city);
        area = findViewById(R.id.area);
        streetAddress = findViewById(R.id.streetAddress);

        next = findViewById(R.id.nextBtn);
        back = findViewById(R.id.backTo);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignUp.this , MainActivity.class);
                startActivity(intent);
            }
        });

        stateToCities = new HashMap<>();
        stateToCities.put("Gujarat" , new String[] {"Ahmedabad" , "Surat" , "Rajkot" , "Baroda"});
        stateToCities.put("Mumbai" , new String[] {"Nasik" , "Sherdi"});

        cityToAreas = new HashMap<>();
        cityToAreas.put("Ahmedabad" , new String[] {"Khokhra" , "Maninagar" , "SateLite"});

        // Step 3: Store State List for Validation
        stateList = Arrays.asList("Gujarat","Mumbai");

        // Step 4: Populate State Dropdown with Full List
        ArrayAdapter<String> stateAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, stateList);
        state.setAdapter(stateAdapter);
        state.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) state.showDropDown();
        });

        // Step 5: Handle State Selection with Validation
        state.setOnItemClickListener((parent, view, position, id) -> {
            String selectedState = (String) parent.getItemAtPosition(position);
            updateCitySuggestions(selectedState);
        });

        state.setOnDismissListener(() -> {
            String enteredState = state.getText().toString().trim();
            if (!stateList.contains(enteredState)) {
                state.setError("Invalid State. Please select from the list.");
                state.setText(""); // Clear invalid input
            }
        });

        // Step 6: Handle City Selection
        city.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCity = (String) parent.getItemAtPosition(position);
            updateAreaSuggestions(selectedCity);
        });

        city.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) city.showDropDown();
        });

        area.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) area.showDropDown();
        });

        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                registerDeliveryPartner();
            }
        });

    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    String selectedDate = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                    dateOfBirth.setText(selectedDate);
                }, year, month, day);
        datePickerDialog.show();
    }
    private void registerDeliveryPartner(){

        String dpName, gender, dob, phone, email;
        String s, c, a, sAddress ;

        dpName = name.getText().toString().trim();

        gender = autoCompleteGender.getText().toString();
        if (gender.isEmpty()) {
            autoCompleteGender.setError("Please select your gender");
            return;
        }


        dob = dateOfBirth.getText().toString().trim();
        if (!isAtLeast18YearsOld(dob)) {
            dateOfBirth.setError("You must be at least 18 years old.");
            Toast.makeText(this, "You must be at least 18 years old.", Toast.LENGTH_SHORT).show();
            return;
        }

        phone = pNumber.getText().toString().trim();
        if (!isValidIndianPhoneNumber(phone)) {
            pNumber.setError("Enter a valid mobile number");
            return;
        }

        email = eMail.getText().toString().trim();
        if (!isValidEmail(email)) {
            eMail.setError("Enter a valid email address");
            return;
        }

        s = state.getText().toString().trim();
        c = city.getText().toString().trim();
        a = area.getText().toString().trim();
        sAddress = streetAddress.getText().toString().trim();

        if(TextUtils.isEmpty(dpName) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(email) || TextUtils.isEmpty(dob) || TextUtils.isEmpty(s) ||
                TextUtils.isEmpty(c) || TextUtils.isEmpty(a) || TextUtils.isEmpty(sAddress))
        {
            Toast.makeText(getApplicationContext() , "Please enter all the details..." , Toast.LENGTH_LONG).show();
        }else{

            Map<String , Object> deliveryPartner = new HashMap<>();

            deliveryPartner.put("DeliveryPartnerName" , dpName);
            deliveryPartner.put("Gender", gender);
            deliveryPartner.put("PhoneNumber" , "+91"+phone);
            deliveryPartner.put("EmailId" , email);

            deliveryPartner.put("state" , s);
            deliveryPartner.put("city" , c);
            deliveryPartner.put("area" , a);
            deliveryPartner.put("streetAddress" , sAddress);

            String dpId = db.collection("DeliveryPartnerDetails").document().getId();

            db.collection("DeliveryPartnerDetails").document(dpId).set(deliveryPartner).addOnSuccessListener(aVoid ->
            {
                Toast.makeText(getApplicationContext() , "Delivery Partner Registered Successfully" , Toast.LENGTH_LONG).show();
            }).addOnFailureListener(e -> {
                Toast.makeText(getApplicationContext() , "Error " + e.getMessage(), Toast.LENGTH_LONG).show();
            });

            Intent i = new Intent(getApplicationContext() , RegistrationStep2.class);
            i.putExtra("dpId" , dpId);
            startActivity(i);

        }
    }
    private void updateCitySuggestions(String state){
        /*String[] cities = stateToCities.get(state);

        if(cities != null){

            ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(this , android.R.layout.simple_dropdown_item_1line , cities);
            city.setAdapter(cityAdapter);
        }else{
            Toast.makeText(this , "No citites found for selected state" , Toast.LENGTH_LONG).show();
        }*/
        String[] cities = stateToCities.get(state);
        if (cities != null) {
            ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cities);
            city.setAdapter(cityAdapter);
            city.setText(""); // Clear previous selection
            area.setText(""); // Reset area selection
        } else {
            Toast.makeText(this, "No cities found for selected state", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateAreaSuggestions(String city){
        /*String[] areas = cityToAreas.get(city);

        if(areas != null){
            ArrayAdapter<String> areaAdapter = new ArrayAdapter<>(this , android.R.layout.simple_dropdown_item_1line , areas);
            area.setAdapter(areaAdapter);
        }else{
            Toast.makeText(this , "No  found areas found for selected city" , Toast.LENGTH_LONG).show();
        }*/
        String[] areas = cityToAreas.get(city);
        if (areas != null) {
            ArrayAdapter<String> areaAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, areas);
            area.setAdapter(areaAdapter);
            area.setText(""); // Clear previous selection
        } else {
            Toast.makeText(this, "No areas found for selected city", Toast.LENGTH_SHORT).show();
        }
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
    private boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isAtLeast18YearsOld(String dob) {
        try {
            String[] parts = dob.split("/");
            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]) - 1; // Calendar month is 0-based
            int year = Integer.parseInt(parts[2]);

            Calendar dobCalendar = Calendar.getInstance();
            dobCalendar.set(year, month, day);

            Calendar today = Calendar.getInstance();

            int age = today.get(Calendar.YEAR) - dobCalendar.get(Calendar.YEAR);

            if (today.get(Calendar.MONTH) < dobCalendar.get(Calendar.MONTH) ||
                    (today.get(Calendar.MONTH) == dobCalendar.get(Calendar.MONTH) && today.get(Calendar.DAY_OF_MONTH) < dobCalendar.get(Calendar.DAY_OF_MONTH))) {
                age--;
            }

            return age >= 18;

        } catch (Exception e) {
            return false; // invalid format
        }
    }
}
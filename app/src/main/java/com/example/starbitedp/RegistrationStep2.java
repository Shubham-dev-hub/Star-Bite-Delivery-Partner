package com.example.starbitedp;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class RegistrationStep2 extends AppCompatActivity {

    Button upload0, upload1 , upload2 , upload3 , upload4 , upload5;
    Button select0, select1 , select2 , select3 , select4 , select5 , submit;
    TextView file0, file1 , file2 , file3 , file4 , file5 ;
    ImageView img0, img1 , img2 , img3 , img4 , img5 , back;

    Uri selectedFileUri;

    private static final int PICK_FILE_REQUEST = 1;

    String btnId ;

    String dpId;
    String documentType;
    FirebaseFirestore firestore;
    StorageReference storageReference;

    Map<String , String> uploadDocuments = new HashMap<>();
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration_step2);

        dpId = getIntent().getStringExtra("dpId");

        back = findViewById(R.id.backTo);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RegistrationStep2.this , SignUp.class);
                startActivity(intent);
            }
        });

        if(dpId == null){
            Toast.makeText(getApplicationContext(), "Delivery Partner Id not found.",Toast.LENGTH_LONG).show();
            finish();
        }
        firestore = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference("DeliveryPartnerDetails/" + dpId + "/documents");

        select0 = findViewById(R.id.select0);
        select1 = findViewById(R.id.select1);
        select2 = findViewById(R.id.select2);
        select3 = findViewById(R.id.select3);
        select4 = findViewById(R.id.select4);
        select5 = findViewById(R.id.select5);

        upload0 = findViewById(R.id.btn0);
        upload1 = findViewById(R.id.btn1);
        upload2 = findViewById(R.id.btn2);
        upload3 = findViewById(R.id.btn3);
        upload4 = findViewById(R.id.btn4);
        upload5 = findViewById(R.id.btn5);
        submit = findViewById(R.id.submitBtn);

        file0 = findViewById(R.id.attached0);
        file1 = findViewById(R.id.attached1);
        file2 = findViewById(R.id.attached2);
        file3 = findViewById(R.id.attached3);
        file4 = findViewById(R.id.attached4);
        file5 = findViewById(R.id.attached5);

        img0 = findViewById(R.id.image0);
        img1 = findViewById(R.id.image1);
        img2 = findViewById(R.id.image2);
        img3 = findViewById(R.id.image3);
        img4 = findViewById(R.id.image4);
        img5 = findViewById(R.id.image5);

        select0.setOnClickListener(view -> selectFile("profile_image", String.valueOf(R.id.btn0)));
        select1.setOnClickListener(view -> selectFile("aadhar_card", String.valueOf(R.id.btn1)));
        select2.setOnClickListener(view -> selectFile("driving_license", String.valueOf(R.id.btn2)));
        select3.setOnClickListener(view -> selectFile("pan_card", String.valueOf(R.id.btn3)));
        select4.setOnClickListener(view -> selectFile("Bank_passbook", String.valueOf(R.id.btn4)));
        select5.setOnClickListener(view -> selectFile("vehicle_registration_certificate", String.valueOf(R.id.btn5)));

        upload0.setOnClickListener(view -> {
            if(selectedFileUri != null){
                uploadFile();
            }else{
                Toast.makeText(getApplicationContext() , "Please select a file first" , Toast.LENGTH_LONG).show();
            }
        });

        upload1.setOnClickListener(view -> {
            if(selectedFileUri != null){
                uploadFile();
            }else{
                Toast.makeText(getApplicationContext() , "Please select a file first" , Toast.LENGTH_LONG).show();
            }
        });

        upload2.setOnClickListener(view -> {
            if(selectedFileUri != null){
                uploadFile();
            }else{
                Toast.makeText(getApplicationContext() , "Please select a file first" , Toast.LENGTH_LONG).show();
            }
        });

        upload3.setOnClickListener(view -> {
            if(selectedFileUri != null){
                uploadFile();
            }else{
                Toast.makeText(getApplicationContext() , "Please select a file first" , Toast.LENGTH_LONG).show();
            }
        });

        upload4.setOnClickListener(view -> {
            if(selectedFileUri != null){
                uploadFile();
            }else{
                Toast.makeText(getApplicationContext() , "Please select a file first" , Toast.LENGTH_LONG).show();
            }
        });

        upload5.setOnClickListener(view -> {
            if(selectedFileUri != null){
                uploadFile();
            }else{
                Toast.makeText(getApplicationContext() , "Please select a file first" , Toast.LENGTH_LONG).show();
            }
        });

        submit.setOnClickListener(view -> {
            if(uploadDocuments.size() == 6){
                saveDocumentsToFirestore();
            }else{
                Toast.makeText(getApplicationContext() , "Please upload all documents before submit" , Toast.LENGTH_LONG).show();
            }
        });
    }

    private void selectFile(String dType , String bId){
        btnId = bId;
        documentType  = dType;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent,PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == PICK_FILE_REQUEST && resultCode == AppCompatActivity.RESULT_OK && data != null && data.getData() != null){
            selectedFileUri = data.getData();

            if(getContentResolver().getType(selectedFileUri).startsWith("image/")){

                if (Objects.equals(btnId, String.valueOf(R.id.btn0))) {
                    img0.setImageURI(selectedFileUri);
                    img0.setVisibility(TextView.VISIBLE);
                    file0.setText(selectedFileUri.getLastPathSegment());
                }else{
                    if(Objects.equals(btnId, String.valueOf(R.id.btn1))) {
                        img1.setImageURI(selectedFileUri);
                        img1.setVisibility(TextView.VISIBLE);
                        file1.setText(selectedFileUri.getLastPathSegment());
                    }else{
                        if(Objects.equals(btnId, String.valueOf(R.id.btn2))) {
                            img2.setImageURI(selectedFileUri);
                            img2.setVisibility(TextView.VISIBLE);
                            file2.setText(selectedFileUri.getLastPathSegment());
                        }else{
                            if(Objects.equals(btnId, String.valueOf(R.id.btn3))) {
                                img3.setImageURI(selectedFileUri);
                                img3.setVisibility(TextView.VISIBLE);
                                file3.setText(selectedFileUri.getLastPathSegment());
                            }else{
                                if(Objects.equals(btnId, String.valueOf(R.id.btn4))) {
                                    img4.setImageURI(selectedFileUri);
                                    img4.setVisibility(TextView.VISIBLE);
                                    file4.setText(selectedFileUri.getLastPathSegment());
                                }else{
                                    img5.setImageURI(selectedFileUri);
                                    img5.setVisibility(TextView.VISIBLE);
                                    file5.setText(selectedFileUri.getLastPathSegment());
                                }
                            }
                        }
                    }
                }
            }else{
                file1.setText(selectedFileUri.getLastPathSegment());
            }
        }
    }

    private String getFileExtension(Uri uri){
        ContentResolver cR = getContentResolver();
        MimeTypeMap mime = MimeTypeMap.getSingleton();
        return mime.getExtensionFromMimeType(cR.getType(uri));
    }

    private void uploadFile(){
        if(selectedFileUri != null){
            StorageReference fileRef = storageReference.child(documentType + "." + getFileExtension(selectedFileUri));
            fileRef.putFile(selectedFileUri).addOnSuccessListener(takeSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri ->{
                uploadDocuments.put(documentType , uri.toString());
                Toast.makeText(getApplicationContext() , "Uploaded Successfully" , Toast.LENGTH_LONG).show();

            })).addOnFailureListener(e -> Toast.makeText(getApplicationContext() , "Failed" + e.getMessage(), Toast.LENGTH_LONG).show());

        }
    }

    private void saveDocumentsToFirestore() {
        DocumentReference docRef = firestore.collection("DeliveryPartnerDetails").document(dpId);
        docRef.update("documents" , uploadDocuments).addOnSuccessListener(aVoid -> {

            Toast.makeText(getApplicationContext() , "All documents saved Successfully" , Toast.LENGTH_LONG).show();
            finish();
            Intent intent = new Intent(RegistrationStep2.this , HomeScreen.class);
            intent.putExtra("dpId" , dpId);
            startActivity(intent);

        }).addOnFailureListener(e -> Toast.makeText(getApplicationContext() , "Failed to save documents" , Toast.LENGTH_LONG).show());
    }
}
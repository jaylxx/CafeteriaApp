package com.example.cafeteriaapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class SignInActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnSignIn;
    CheckBox cbRememberMe;
    TextView tvGoToSignUp;
    SharedPreferences prefs;
    private FirebaseAuth auth;

    static final String PREFS_NAME = "login_prefs";
    static final String KEY_EMAIL = "email";
    static final String KEY_REMEMBER = "remember_me";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            startActivity(new Intent(SignInActivity.this, HomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_sign_in);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvGoToSignUp = findViewById(R.id.tvGoToSignUp);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        loadUser();

        btnSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(SignInActivity.this, "יש למלא את כל השדות", Toast.LENGTH_SHORT).show();
                    return;
                }

                auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            if (cbRememberMe.isChecked()) {
                                saveUser(email);
                            }
                            startActivity(new Intent(SignInActivity.this, HomeActivity.class));
                            finish();
                        } else {
                            Toast.makeText(SignInActivity.this, task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        });

        cbRememberMe.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    Toast.makeText(SignInActivity.this, "זכור אותי מופעל", Toast.LENGTH_SHORT).show();
                } else {
                    if (prefs.getBoolean(KEY_REMEMBER, false)) {
                        showForgetSnackbar();
                    } else {
                        Toast.makeText(SignInActivity.this, "זכור אותי בוטל", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        tvGoToSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignInActivity.this, SignUpActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void saveUser(String email) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.putString(KEY_EMAIL, email);
        editor.putBoolean(KEY_REMEMBER, true);
        editor.apply();
    }

    private void loadUser() {
        if (prefs.getBoolean(KEY_REMEMBER, false)) {
            etEmail.setText(prefs.getString(KEY_EMAIL, ""));
            cbRememberMe.setChecked(true);
        }
    }

    private void showForgetSnackbar() {
        Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), "לשכוח את פרטי ההתחברות השמורים?", Snackbar.LENGTH_LONG);
        snackbar.setAction("כן, לשכוח", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().clear().apply();
                Toast.makeText(SignInActivity.this, "הפרטים נמחקו", Toast.LENGTH_SHORT).show();
            }
        });
        snackbar.setActionTextColor(getColor(R.color.orange));
        snackbar.addCallback(new Snackbar.Callback() {
            @Override
            public void onDismissed(Snackbar transientBottomBar, int event) {
                if (event != DISMISS_EVENT_ACTION) {
                    cbRememberMe.setChecked(true);
                }
            }
        });
        snackbar.show();
    }
}

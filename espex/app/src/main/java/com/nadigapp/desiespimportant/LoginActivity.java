package com.nadigapp.desiespimportant;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends Activity {

    // ================ PROFESSIONAL UI STYLING ================ //
    private static final int PRIMARY_COLOR = Color.parseColor("#2196F3");
    private static final int CARD_COLOR = Color.parseColor("#1E1E1E");
    private static final int TEXT_PRIMARY = Color.parseColor("#FFFFFF");
    private static final int TEXT_SECONDARY = Color.parseColor("#B0B0B0");
    private static final float CORNER_RADIUS = 16.0f;
    // ======================================================== //

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private Button btnSave;
    private CheckBox cbRemember;

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    private static final String PREF_NAME = "login_prefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_REMEMBER = "remember";

    // REAL USERNAME AND PASSWORD STORED HERE (NOT VISIBLE TO USER)
    private static final String REAL_USERNAME = "dark";
    private static final String REAL_PASSWORD = "dark";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        editor = sharedPreferences.edit();

        // Create the professional layout
        createStableProfessionalLayout();

        // Setup listeners
        setupStableListeners();

        // Apply fade-in animation
        applyFadeInAnimation();
    }

    private void createStableProfessionalLayout() {
        // Main layout with dark background
        RelativeLayout mainLayout = new RelativeLayout(this);
        mainLayout.setBackgroundColor(Color.parseColor("#121212"));

        // Login Card Container
        LinearLayout loginCard = new LinearLayout(this);
        loginCard.setOrientation(LinearLayout.VERTICAL);
        loginCard.setId(View.generateViewId()); // Generate unique ID

        // Create card background
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(CARD_COLOR);
        cardBg.setCornerRadius(CORNER_RADIUS);
        cardBg.setStroke(2, Color.parseColor("#404040"));

        loginCard.setBackground(cardBg);
        loginCard.setPadding(dp(24), dp(24), dp(24), dp(24));

        // Card layout params
        RelativeLayout.LayoutParams cardParams = new RelativeLayout.LayoutParams(
            dp(320), RelativeLayout.LayoutParams.WRAP_CONTENT);
        cardParams.addRule(RelativeLayout.CENTER_IN_PARENT);
        loginCard.setLayoutParams(cardParams);

        // Title
        TextView tvTitle = new TextView(this);
        tvTitle.setText("SECURE LOGIN");
        tvTitle.setTextColor(TEXT_PRIMARY);
        tvTitle.setTextSize(24);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setGravity(android.view.Gravity.CENTER);
        tvTitle.setPadding(0, 0, 0, dp(20));
        loginCard.addView(tvTitle);

        // Username field
        LinearLayout usernameLayout = new LinearLayout(this);
        usernameLayout.setOrientation(LinearLayout.VERTICAL);

        TextView usernameLabel = new TextView(this);
        usernameLabel.setText("USERNAME");
        usernameLabel.setTextColor(TEXT_SECONDARY);
        usernameLabel.setTextSize(12);
        usernameLabel.setPadding(0, 0, 0, dp(4));
        usernameLayout.addView(usernameLabel);

        etUsername = new EditText(this);
        etUsername.setHint("Enter username");
        etUsername.setHintTextColor(Color.parseColor("#666666"));
        etUsername.setTextColor(TEXT_PRIMARY);
        etUsername.setTextSize(16);
        etUsername.setBackground(createInputBackground());
        etUsername.setPadding(dp(16), dp(12), dp(16), dp(12));
        etUsername.setInputType(InputType.TYPE_CLASS_TEXT);

        LinearLayout.LayoutParams usernameParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        etUsername.setLayoutParams(usernameParams);
        usernameLayout.addView(etUsername);

        loginCard.addView(usernameLayout);

        // Add spacing
        View space1 = new View(this);
        space1.setLayoutParams(new LinearLayout.LayoutParams(
								   ViewGroup.LayoutParams.MATCH_PARENT, dp(16)));
        loginCard.addView(space1);

        // Password field
        LinearLayout passwordLayout = new LinearLayout(this);
        passwordLayout.setOrientation(LinearLayout.VERTICAL);

        TextView passwordLabel = new TextView(this);
        passwordLabel.setText("PASSWORD");
        passwordLabel.setTextColor(TEXT_SECONDARY);
        passwordLabel.setTextSize(12);
        passwordLabel.setPadding(0, 0, 0, dp(4));
        passwordLayout.addView(passwordLabel);

        etPassword = new EditText(this);
        etPassword.setHint("Enter password");
        etPassword.setHintTextColor(Color.parseColor("#666666"));
        etPassword.setTextColor(TEXT_PRIMARY);
        etPassword.setTextSize(16);
        etPassword.setBackground(createInputBackground());
        etPassword.setPadding(dp(16), dp(12), dp(16), dp(12));
        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());

        LinearLayout.LayoutParams passwordParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        etPassword.setLayoutParams(passwordParams);
        passwordLayout.addView(etPassword);

        loginCard.addView(passwordLayout);

        // Add spacing
        View space2 = new View(this);
        space2.setLayoutParams(new LinearLayout.LayoutParams(
								   ViewGroup.LayoutParams.MATCH_PARENT, dp(16)));
        loginCard.addView(space2);

        // Remember me checkbox
        LinearLayout rememberLayout = new LinearLayout(this);
        rememberLayout.setOrientation(LinearLayout.HORIZONTAL);
        rememberLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

        cbRemember = new CheckBox(this);
        cbRemember.setText("Remember me");
        cbRemember.setTextColor(TEXT_SECONDARY);
        cbRemember.setTextSize(14);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            cbRemember.setButtonTintList(android.content.res.ColorStateList.valueOf(PRIMARY_COLOR));
        }

        rememberLayout.addView(cbRemember);
        loginCard.addView(rememberLayout);

        // Add spacing
        View space3 = new View(this);
        space3.setLayoutParams(new LinearLayout.LayoutParams(
								   ViewGroup.LayoutParams.MATCH_PARENT, dp(20)));
        loginCard.addView(space3);

        // Button container
        LinearLayout buttonContainer = new LinearLayout(this);
        buttonContainer.setOrientation(LinearLayout.HORIZONTAL);

        // Login Button
        btnLogin = new Button(this);
        btnLogin.setText("LOGIN");
        btnLogin.setTextColor(Color.WHITE);
        btnLogin.setTextSize(16);
        btnLogin.setTypeface(Typeface.DEFAULT_BOLD);
        btnLogin.setAllCaps(false);
        btnLogin.setBackground(createButtonBackground(PRIMARY_COLOR));

        LinearLayout.LayoutParams loginBtnParams = new LinearLayout.LayoutParams(
            0, dp(48), 1);
        loginBtnParams.setMargins(0, 0, dp(8), 0);
        btnLogin.setLayoutParams(loginBtnParams);

        // Save Button
        btnSave = new Button(this);
        btnSave.setText("SAVE");
        btnSave.setTextColor(Color.WHITE);
        btnSave.setTextSize(16);
        btnSave.setTypeface(Typeface.DEFAULT_BOLD);
        btnSave.setAllCaps(false);
        btnSave.setBackground(createButtonBackground(Color.parseColor("#607D8B")));

        LinearLayout.LayoutParams saveBtnParams = new LinearLayout.LayoutParams(
            0, dp(48), 1);
        saveBtnParams.setMargins(dp(8), 0, 0, 0);
        btnSave.setLayoutParams(saveBtnParams);

        buttonContainer.addView(btnLogin);
        buttonContainer.addView(btnSave);

        loginCard.addView(buttonContainer);

        // Footer
        TextView footer = new TextView(this);
        footer.setText("Secure Authentication");
        footer.setTextColor(Color.parseColor("#666666"));
        footer.setTextSize(10);
        footer.setGravity(android.view.Gravity.CENTER);
        footer.setPadding(0, dp(20), 0, 0);
        loginCard.addView(footer);

        // Add card to main layout
        mainLayout.addView(loginCard);
        setContentView(mainLayout);

        // Set empty fields
        etUsername.setText("");
        etPassword.setText("");

        // Check if remember me was checked before
        boolean remember = sharedPreferences.getBoolean(KEY_REMEMBER, false);
        cbRemember.setChecked(remember);

        if (remember) {
            String savedUser = sharedPreferences.getString(KEY_USERNAME, "");
            String savedPass = sharedPreferences.getString(KEY_PASSWORD, "");
            etUsername.setText(savedUser);
            etPassword.setText(savedPass);
        }
    }

    private GradientDrawable createInputBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#2A2A2A"));
        bg.setCornerRadius(8);
        bg.setStroke(1, Color.parseColor("#404040"));
        return bg;
    }

    private GradientDrawable createButtonBackground(int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(8);
        return bg;
    }

    private void setupStableListeners() {
        // Login Button Click
        btnLogin.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(final View view) {
					// Simple button animation
					view.setAlpha(0.7f);
					new Handler().postDelayed(new Runnable() {
							@Override
							public void run() {
								view.setAlpha(1.0f);
							}
						}, 100);

					String username = etUsername.getText().toString().trim();
					String password = etPassword.getText().toString().trim();

					if (validateInputs(username, password)) {
						performLogin(username, password);
					}
				}
			});

        // Save Button Click
        btnSave.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(final View view) {
					// Simple button animation
					view.setAlpha(0.7f);
					new Handler().postDelayed(new Runnable() {
							@Override
							public void run() {
								view.setAlpha(1.0f);
							}
						}, 100);

					saveCredentials();
				}
			});

        // Clear Saved Button (Long press)
        btnSave.setOnLongClickListener(new View.OnLongClickListener() {
				@Override
				public boolean onLongClick(View view) {
					clearSavedCredentials();
					return true;
				}
			});

        // Remember Checkbox
        cbRemember.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View view) {
					if (!cbRemember.isChecked()) {
						disableAutoLogin();
					}
				}
			});
    }

    private boolean validateInputs(String username, String password) {
        boolean isValid = true;

        if (username.isEmpty()) {
            etUsername.setError("Username required");
            isValid = false;
        } else {
            etUsername.setError(null);
        }

        if (password.isEmpty()) {
            etPassword.setError("Password required");
            isValid = false;
        } else {
            etPassword.setError(null);
        }

        return isValid;
    }

    private void performLogin(String username, String password) {
        // Check against REAL stored credentials
        if (username.equals(REAL_USERNAME) && password.equals(REAL_PASSWORD)) {
            // Show success message
            Toast.makeText(LoginActivity.this, "✓ Authentication Successful", Toast.LENGTH_SHORT).show();

            // Save credentials if remember is checked
            if (cbRemember.isChecked()) {
                editor.putString(KEY_USERNAME, username);
                editor.putString(KEY_PASSWORD, password);
                editor.putBoolean(KEY_REMEMBER, true);
                editor.apply();
            } else {
                editor.clear();
                editor.apply();
            }

            // Delay before navigation for smooth transition
            new Handler().postDelayed(new Runnable() {
					@Override
					public void run() {
						// Go to MainActivity
						Intent intent = new Intent(LoginActivity.this, MainActivity.class);
						startActivity(intent);
						finish();
					}
				}, 500);

        } else {
            // Invalid credentials
            Toast.makeText(LoginActivity.this, "✗ Invalid credentials", Toast.LENGTH_LONG).show();
        }
    }

    private void saveCredentials() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(LoginActivity.this, "Please enter both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_PASSWORD, password);
        editor.putBoolean(KEY_REMEMBER, true);
        editor.apply();

        cbRemember.setChecked(true);
        Toast.makeText(LoginActivity.this, "✓ Credentials saved", Toast.LENGTH_SHORT).show();
    }

    private void clearSavedCredentials() {
        editor.clear();
        editor.apply();
        etUsername.setText("");
        etPassword.setText("");
        cbRemember.setChecked(false);
        Toast.makeText(LoginActivity.this, "✗ Credentials cleared", Toast.LENGTH_SHORT).show();
    }

    private void disableAutoLogin() {
        editor.remove(KEY_USERNAME);
        editor.remove(KEY_PASSWORD);
        editor.remove(KEY_REMEMBER);
        editor.apply();
        Toast.makeText(LoginActivity.this, "Auto-login disabled", Toast.LENGTH_SHORT).show();
    }

    private void applyFadeInAnimation() {
        AlphaAnimation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(800);
        fadeIn.setFillAfter(true);
        findViewById(android.R.id.content).startAnimation(fadeIn);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onBackPressed() {
        finishAffinity();
        System.exit(0);
    }
}

package com.nadigapp.desiespimportant;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.util.SparseBooleanArray;
import android.util.TypedValue;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.io.DataOutputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity implements OnClickListener {

	String gameName="com.dts.freefireth";
	static int gameType=1;
	static int bit=1;
    
    static {
        System.loadLibrary("native-lib");
    }

    private LinearLayout linear1;
	private LinearLayout linear2;
	private TextView textview1;
	private EditText edittext1;
	private EditText edittext2;
	private Button button1;
	private Spinner spin;

	// Status display views
	private LinearLayout statusContainer;
	private TextView statusRoot;
	private TextView statusStorage;
	private TextView statusSystem;
	private TextView statusDevice;

	private SharedPreferences save;
	private boolean isDisplay = false;
    private boolean isMenuDis = false;
	Context ctx;
	View menu;

	int mx,my;

	public static String socket;
	public String MemHack;
    Process process;

	public String daemonPath;
	public String daemonPath64;

    private RadioButton radiobutton1;
	private RadioButton radiobutton2;
	private RadioButton radiobutton6;
	private RadioButton radiobutton3;

	static boolean isRoot = false;
	static boolean rootMod = false;
	static boolean is64 = false;
	static boolean bitMod = false;
	static boolean isIND = false;
	static boolean isInt = true;
	static boolean verMod = true;

	String indMEM;
	public boolean onESP = false;
	public boolean isDaemon = false;

	private RadioGroup radiogroup1,radiogroup2,radiogroup3;
	public Button mbutton1,mbutton2;

    @Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		SharedPreferences prefs = getSharedPreferences("login_prefs", MODE_PRIVATE);
		boolean isLoggedIn = prefs.getBoolean("remember", false);

		if (!isLoggedIn) {
			Intent intent = new Intent(this, LoginActivity.class);
			startActivity(intent);
			finish();
		} else {
			loginsucess();
		}
	}

	public void launchFreeFire() {
		try {
			String packageName = "com.dts.freefireth";

			PackageManager pm = getPackageManager();
			PackageInfo info = null;
			try {
				info = pm.getPackageInfo(packageName, 0);
			} catch (PackageManager.NameNotFoundException e) {
				Toast.makeText(this, "Free Fire not installed!", Toast.LENGTH_LONG).show();
				try {
					startActivity(new Intent(Intent.ACTION_VIEW, 
											 Uri.parse("market://details?id=" + packageName)));
				} catch (Exception ex) {
					startActivity(new Intent(Intent.ACTION_VIEW,
											 Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)));
				}
				return;
			}

			Intent launchIntent = pm.getLaunchIntentForPackage(packageName);

			if (launchIntent != null) {
				launchIntent.addFlags(
					Intent.FLAG_ACTIVITY_NEW_TASK |
					Intent.FLAG_ACTIVITY_CLEAR_TOP |
					Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
				);
				startActivity(launchIntent);
				Toast.makeText(this, "✓ Launching Free Fire...", Toast.LENGTH_SHORT).show();
			} else {
				try {
					Intent intent = new Intent(Intent.ACTION_MAIN);
					intent.addCategory(Intent.CATEGORY_LAUNCHER);
					intent.setPackage(packageName);
					intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					startActivity(intent);
					Toast.makeText(this, "✓ Starting Free Fire...", Toast.LENGTH_SHORT).show();
				} catch (Exception e) {
					Toast.makeText(this, "Cannot launch Free Fire", Toast.LENGTH_LONG).show();
				}
			}

		} catch (Exception e) {
			Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
		}
	}

	void loginsucess(){
		setContentView(R.layout.main);
		CheckFloatViewPermission();
		ctx = this;

		if(!isConfigExist()) {
			Init();
		}

		initializeUIComponents();
		setupEventListeners();
		
		ExecuteElf("su -c");
		loadAssets();	
		loadAssets64();
		socket = daemonPath;
		
		applyProfessionalUI();
		initializeLogic();
	}

	private void initializeUIComponents() {
		linear1 = (LinearLayout) findViewById(R.id.linear1);
		linear2 = (LinearLayout) findViewById(R.id.linear2);
		textview1 = (TextView) findViewById(R.id.textview1);
		edittext1 = (EditText) findViewById(R.id.edittext1);
		edittext2 = (EditText) findViewById(R.id.edittext2);
		button1 = (Button) findViewById(R.id.button1);
		mbutton1 = (Button) findViewById(R.id.button1);
		mbutton2 = (Button) findViewById(R.id.button2);
		
		radiogroup1 = (RadioGroup) findViewById(R.id.radioInd);
		radiogroup2 = (RadioGroup) findViewById(R.id.radioMod);
		radiogroup3 = (RadioGroup) findViewById(R.id.radioBit);
		
		radiobutton1 = (RadioButton) findViewById(R.id.radiobutton1);
		radiobutton2 = (RadioButton) findViewById(R.id.radiobutton2);
		radiobutton3 = (RadioButton) findViewById(R.id.radiobutton3);
		radiobutton6 = (RadioButton) findViewById(R.id.radiobutton6);
		
		spin = (Spinner) findViewById(R.id.spinner);
		
		// Try to find existing status container first
		statusContainer = (LinearLayout) findViewById(R.id.statusContainer);
	}

	private void setupEventListeners() {
		mbutton1.setOnClickListener(this);
		mbutton2.setOnClickListener(this);

		final String[] vers = {"Free Fire"};
		ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vers);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spin.setAdapter(dataAdapter);
		spin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
				gameName = "com.dts.freefireth";
				gameType=1;
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {
			}
		});

		radiogroup1.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(RadioGroup group, int checkedId) {
				switch (checkedId) {
					case R.id.radiobutton1:
						isIND = true;
						isInt = false;
						indMEM = "IND";
						verMod = true;
						break;
					case R.id.radiobutton2:
						isInt = true;
						isIND = false;
						indMEM = "INTER";
						verMod = true;
						break;
				}
			}
		});

		radiogroup2.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(RadioGroup group, int checkedId) {
				switch (checkedId) {
					case R.id.radiobutton3:
						isRoot = true;
						ExecuteElf("su -c");
						rootMod = true;
						break;
				}
			}
		});

		radiogroup3.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(RadioGroup group, int checkedId) {
				switch (checkedId) {
					case R.id.radiobutton6:
						is64 = true;
						bitMod = true;
						break;
				}
			}
		});
	}

	private void applyProfessionalUI() {
		// First, create status display if it doesn't exist
		createStatusDisplay();
		
		// Apply main background gradient
		if (linear1 != null) {
			linear1.setBackgroundColor(Color.parseColor("#0A0A12"));
		}

		// Main container with elegant dark theme
		if (linear2 != null) {
			// Create gradient background for main container
			int[] containerColors = { 
				Color.parseColor("#1A1A2E"), 
				Color.parseColor("#16213E"),
				Color.parseColor("#0F3460")
			};
			android.graphics.drawable.GradientDrawable containerBg = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, 
				containerColors
			);
			containerBg.setCornerRadius(24);
			containerBg.setStroke(2, Color.parseColor("#4CC9F0"));
			linear2.setBackground(containerBg);
			linear2.setElevation(8);
			linear2.setPadding(20, 20, 20, 20);
		}

		// Title styling
		if (textview1 != null) {
			textview1.setTextColor(Color.WHITE);
			textview1.setTextSize(20);
			textview1.setShadowLayer(4, 2, 2, Color.parseColor("#000000"));
		}

		// Style edit texts
		styleEditText(edittext1);
		styleEditText(edittext2);

		// Style main buttons
		styleMainButton(mbutton1, "START ESP", "#10B981", "#059669");
		styleMainButton(mbutton2, "STOP ESP", "#EF4444", "#DC2626");
		
		// Style the main button
		if (button1 != null) {
			styleButton(button1, "#3B82F6", "#2563EB");
		}

		// Style radio groups
		styleRadioGroup(radiogroup1);
		styleRadioGroup(radiogroup2);
		styleRadioGroup(radiogroup3);
		
		// Style radio buttons
		styleRadioButton(radiobutton1);
		styleRadioButton(radiobutton2);
		styleRadioButton(radiobutton3);
		styleRadioButton(radiobutton6);

		// Style spinner
		if (spin != null) {
			styleSpinner(spin);
		}

		// Update status display
		updateStatusDisplay();
	}

	private void createStatusDisplay() {
		// If status container doesn't exist in XML, create it programmatically
		if (statusContainer == null && linear1 != null) {
			// Create status container
			statusContainer = new LinearLayout(this);
			statusContainer.setOrientation(LinearLayout.VERTICAL);
			LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT,
				LinearLayout.LayoutParams.WRAP_CONTENT
			);
			containerParams.setMargins(16, 16, 16, 16);
			statusContainer.setLayoutParams(containerParams);
			statusContainer.setId(View.generateViewId());
			
			// Add status container to linear1
			if (linear1 instanceof LinearLayout) {
				((LinearLayout) linear1).addView(statusContainer, 0); // Add at top
			}
		}
		
		// If we have a container, populate it
		if (statusContainer != null) {
			// Clear existing views
			statusContainer.removeAllViews();
			
			// Create status panel background
			int[] statusBgColors = { 
				Color.parseColor("#1E293B"), 
				Color.parseColor("#334155") 
			};
			android.graphics.drawable.GradientDrawable statusBg = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT, 
				statusBgColors
			);
			statusBg.setCornerRadius(16);
			statusBg.setStroke(1, Color.parseColor("#475569"));
			statusContainer.setBackground(statusBg);
			statusContainer.setPadding(16, 16, 16, 16);
			statusContainer.setElevation(4);
			
			// Create status title
			TextView statusTitle = new TextView(this);
			statusTitle.setText("📊 SYSTEM STATUS");
			statusTitle.setTextColor(Color.WHITE);
			statusTitle.setTextSize(16);
			statusTitle.setPadding(0, 0, 0, 12);
			statusContainer.addView(statusTitle);
			
			// Create status grid layout
			LinearLayout statusGrid = new LinearLayout(this);
			statusGrid.setOrientation(LinearLayout.HORIZONTAL);
			statusGrid.setLayoutParams(new LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT,
				LinearLayout.LayoutParams.WRAP_CONTENT
			));
			
			// Left column
			LinearLayout leftCol = new LinearLayout(this);
			leftCol.setOrientation(LinearLayout.VERTICAL);
			leftCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
			
			// Right column
			LinearLayout rightCol = new LinearLayout(this);
			rightCol.setOrientation(LinearLayout.VERTICAL);
			rightCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
			
			// Create status items
			statusRoot = createStatusItem("ROOT ACCESS", "Checking...", leftCol);
			statusStorage = createStatusItem("STORAGE", "Calculating...", leftCol);
			statusSystem = createStatusItem("SYSTEM", "Android " + Build.VERSION.RELEASE, rightCol);
			statusDevice = createStatusItem("DEVICE", Build.MODEL.length() > 15 ? 
				Build.MODEL.substring(0, 15) + "..." : Build.MODEL, rightCol);
			
			statusGrid.addView(leftCol);
			statusGrid.addView(rightCol);
			statusContainer.addView(statusGrid);
		}
	}

	private TextView createStatusItem(String label, String value, ViewGroup parent) {
		LinearLayout itemLayout = new LinearLayout(this);
		itemLayout.setOrientation(LinearLayout.VERTICAL);
		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT
		);
		params.bottomMargin = 8;
		itemLayout.setLayoutParams(params);
		
		// Label
		TextView labelView = new TextView(this);
		labelView.setText(label);
		labelView.setTextColor(Color.parseColor("#94A3B8"));
		labelView.setTextSize(12);
		labelView.setLayoutParams(new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT
		));
		
		// Value
		TextView valueView = new TextView(this);
		valueView.setText(value);
		valueView.setTextColor(Color.WHITE);
		valueView.setTextSize(14);
		valueView.setLayoutParams(new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT
		));
		
		itemLayout.addView(labelView);
		itemLayout.addView(valueView);
		parent.addView(itemLayout);
		
		return valueView;
	}

	private void updateStatusDisplay() {
		if (statusRoot != null) {
			// Check root access
			boolean hasRoot = checkRootAccess();
			statusRoot.setText(hasRoot ? "✓ GRANTED" : "✗ DENIED");
			statusRoot.setTextColor(hasRoot ? Color.parseColor("#10B981") : Color.parseColor("#EF4444"));
		}
		
		if (statusStorage != null) {
			// Get storage info
			String storageInfo = getStorageInfo();
			statusStorage.setText(storageInfo);
		}
	}

	private boolean checkRootAccess() {
		// Simple root access check
		try {
			Process process = Runtime.getRuntime().exec("su");
			OutputStream os = process.getOutputStream();
			os.write("exit\n".getBytes());
			os.flush();
			os.close();
			int exitValue = process.waitFor();
			return exitValue == 0;
		} catch (Exception e) {
			return false;
		}
	}

	private String getStorageInfo() {
		try {
			StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
			long blockSize = stat.getBlockSizeLong();
			long totalBlocks = stat.getBlockCountLong();
			long availableBlocks = stat.getAvailableBlocksLong();
			
			long totalGB = (totalBlocks * blockSize) / (1024 * 1024 * 1024);
			long freeGB = (availableBlocks * blockSize) / (1024 * 1024 * 1024);
			
			return freeGB + "GB / " + totalGB + "GB";
		} catch (Exception e) {
			return "N/A";
		}
	}

	private void styleEditText(EditText editText) {
		if (editText == null) return;
		
		int[] editColors = { 
			Color.parseColor("#1E293B"), 
			Color.parseColor("#334155") 
		};
		android.graphics.drawable.GradientDrawable editBg = new android.graphics.drawable.GradientDrawable(
			android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, 
			editColors
		);
		editBg.setCornerRadius(12);
		editBg.setStroke(1, Color.parseColor("#475569"));
		editText.setBackground(editBg);
		editText.setPadding(16, 12, 16, 12);
		editText.setTextColor(Color.WHITE);
		editText.setHintTextColor(Color.parseColor("#94A3B8"));
		editText.setTextSize(14);
		editText.setElevation(2);
	}

	private void styleButton(Button button, String startColor, String endColor) {
		if (button == null) return;
		
		int[] buttonColors = { 
			Color.parseColor(startColor), 
			Color.parseColor(endColor) 
		};
		android.graphics.drawable.GradientDrawable buttonBg = new android.graphics.drawable.GradientDrawable(
			android.graphics.drawable.GradientDrawable.Orientation.TL_BR, 
			buttonColors
		);
		buttonBg.setCornerRadius(12);
		button.setBackground(buttonBg);
		button.setPadding(16, 12, 16, 12);
		button.setTextColor(Color.WHITE);
		button.setTextSize(14);
		button.setElevation(4);
	}

	private void styleMainButton(Button button, String text, String startColor, String endColor) {
		if (button == null) return;
		
		button.setText(text);
		int[] buttonColors = { 
			Color.parseColor(startColor), 
			Color.parseColor(endColor) 
		};
		android.graphics.drawable.GradientDrawable buttonBg = new android.graphics.drawable.GradientDrawable(
			android.graphics.drawable.GradientDrawable.Orientation.TL_BR, 
			buttonColors
		);
		buttonBg.setCornerRadius(16);
		button.setBackground(buttonBg);
		button.setPadding(24, 16, 24, 16);
		button.setTextColor(Color.WHITE);
		button.setTextSize(16);
		button.setElevation(6);
	}

	private void styleRadioGroup(RadioGroup radioGroup) {
		if (radioGroup == null) return;
		
		ViewGroup parent = (ViewGroup) radioGroup.getParent();
		if (parent != null) {
			int[] groupColors = { 
				Color.parseColor("#1E293B"), 
				Color.parseColor("#334155") 
			};
			android.graphics.drawable.GradientDrawable groupBg = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, 
				groupColors
			);
			groupBg.setCornerRadius(12);
			groupBg.setStroke(1, Color.parseColor("#475569"));
			parent.setBackground(groupBg);
			parent.setPadding(16, 16, 16, 16);
			parent.setElevation(2);
		}
	}

	private void styleRadioButton(RadioButton radioButton) {
		if (radioButton == null) return;
		
		radioButton.setTextColor(Color.WHITE);
		radioButton.setTextSize(14);
		radioButton.setPadding(8, 8, 8, 8);
	}

	private void styleSpinner(Spinner spinner) {
		if (spinner == null) return;
		
		int[] spinnerColors = { 
			Color.parseColor("#1E293B"), 
			Color.parseColor("#334155") 
		};
		android.graphics.drawable.GradientDrawable spinnerBg = new android.graphics.drawable.GradientDrawable(
			android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, 
			spinnerColors
		);
		spinnerBg.setCornerRadius(12);
		spinnerBg.setStroke(1, Color.parseColor("#475569"));
		spinner.setBackground(spinnerBg);
		spinner.setPadding(12, 12, 12, 12);
	}

	public void onClick(View v) {
		switch (v.getId()) { 
			case R.id.button1: 
				if (isDisplay == false && isMenuDis == false) { 
					if(!rootMod || !verMod || !bitMod) {
						Toast.makeText(MainActivity.this,"Please Select Settings First !!",Toast.LENGTH_LONG).show();
					} else if (isDisplay == false && isMenuDis == false) { 
						if(isRoot && is64) {
							socket = "su -c " + daemonPath64;
						}
						launchFreeFire();
						startPatcher(); 
						startService(new Intent(this, Overlay.class));
						isDisplay = true;
						isDaemon = true;
					} else { 
						Toast.makeText(MainActivity.this,"Already Started !!",Toast.LENGTH_LONG).show();
					} 
				} 
				break;

			case R.id.button2:
				if(isDisplay == true) {
					isDisplay = false;
					isMenuDis = false;
					isDaemon = false;
					stopService(new Intent(this, FloatingModMenuService.class));
					stopService(new Intent(this, Overlay.class));
				}
				break;
		}
	}

	public void CheckFloatViewPermission() {
		if (!Settings.canDrawOverlays(this)) {
			Toast.makeText(this,"Enable Floating Permission ",Toast.LENGTH_LONG).show();
			startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, 
				Uri.parse("package:" + getPackageName())), 0);
		}
	}

	private boolean isServiceRunning() {
		ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
		if (manager != null) {
			for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
				if (FloatingModMenuService.class.getName().equals(service.service.getClassName())) {
					return true;
				}
			}
		}
		return false;
	}

	void startPatcher() {
		if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
			Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, 
				Uri.parse("package:" + getPackageName()));
			startActivityForResult(intent, 123);
		} else {
			startFloater();
		}
	}

	private void startFloater() {
		if (!isServiceRunning()) {
			startService(new Intent(this, FloatingModMenuService.class));
		} else {
			Toast.makeText(this, "Service Already Running!", Toast.LENGTH_SHORT).show();
		}
	}

	private void ExecuteElf(String shell) {
		String s=shell;
		try {
			Runtime.getRuntime().exec(s,null,null);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void Shell(String str) {
		DataOutputStream dataOutputStream = null;
		try {
			process = Runtime.getRuntime().exec(str);
		} catch (IOException e) {
			e.printStackTrace();
			process = null;
		}
		if (process != null) {
			dataOutputStream = new DataOutputStream(process.getOutputStream());
		}
		try {
			dataOutputStream.flush();
		} catch (IOException e2) {
			e2.printStackTrace();
		}
		try {
			process.waitFor();
		} catch (InterruptedException e3) {
			e3.printStackTrace();
		}
	}

	public void startDaemon() {
		new Thread() {
			public void run() {
				Shell(socket);
			}
		}.start();
	}

	public void loadAssets() {
		String filepath =Environment.getExternalStorageDirectory()+"/Android/data/.tyb";
		FileOutputStream fos = null;
		try {
			fos = new FileOutputStream(filepath);
			byte[] buffer = "DO NOT DELETE".getBytes();
			fos.write(buffer, 0, buffer.length);
			fos.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if(fos != null) {
				try {
					fos.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}

		String pathf = getFilesDir().toString()+"/sock";
		try {	
			OutputStream myOutput = new FileOutputStream(pathf);
			byte[] buffer = new byte[1024];
			int length;
			InputStream myInput = getAssets().open("sock");
			while ((length = myInput.read(buffer)) > 0) {
				myOutput.write(buffer, 0, length);
			}
			myInput.close();
			myOutput.flush();
			myOutput.close();
		} catch (IOException e) { 
		}

		daemonPath = getFilesDir().toString()+"/sock";

		try {
			Runtime.getRuntime().exec("chmod 777 "+daemonPath);
		} catch (IOException e) { 
		}
	}

	public void loadAssets64() {
		String pathf = getFilesDir().toString()+"/sock64";
		try {	
			OutputStream myOutput = new FileOutputStream(pathf);
			byte[] buffer = new byte[1024];
			int length;
			InputStream myInput = getAssets().open("sock64");
			while ((length = myInput.read(buffer)) > 0) {
				myOutput.write(buffer, 0, length);
			}
			myInput.close();
			myOutput.flush();
			myOutput.close();
		} catch (IOException e) { 
		}

		daemonPath64 = getFilesDir().toString()+"/sock64";

		try {
			Runtime.getRuntime().exec("chmod 777 "+daemonPath64);
		} catch (IOException e) { 
		}
	}

	private void initializeLogic() {
		// Main container styling
		if (linear2 != null) {
			int[] containerColors = { 
				Color.parseColor("#1A1A2E"), 
				Color.parseColor("#16213E")
			};
			android.graphics.drawable.GradientDrawable containerBg = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TL_BR, 
				containerColors
			);
			containerBg.setCornerRadius(24);
			containerBg.setStroke(2, Color.parseColor("#4CC9F0"));
			linear2.setElevation(8);
			linear2.setBackground(containerBg);
		}

		// Edit text styling
		if (edittext1 != null) {
			int[] editColors = { 
				Color.parseColor("#1E293B"), 
				Color.parseColor("#334155") 
			};
			android.graphics.drawable.GradientDrawable editBg = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, 
				editColors
			);
			editBg.setCornerRadius(12);
			editBg.setStroke(1, Color.parseColor("#475569"));
			edittext1.setElevation(2);
			edittext1.setBackground(editBg);
			edittext1.setPadding(16, 12, 16, 12);
			edittext1.setTextColor(Color.WHITE);
			edittext1.setHintTextColor(Color.parseColor("#94A3B8"));
		}

		if (edittext2 != null) {
			int[] editColors = { 
				Color.parseColor("#1E293B"), 
				Color.parseColor("#334155") 
			};
			android.graphics.drawable.GradientDrawable editBg = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, 
				editColors
			);
			editBg.setCornerRadius(12);
			editBg.setStroke(1, Color.parseColor("#475569"));
			edittext2.setElevation(2);
			edittext2.setBackground(editBg);
			edittext2.setPadding(16, 12, 16, 12);
			edittext2.setTextColor(Color.WHITE);
			edittext2.setHintTextColor(Color.parseColor("#94A3B8"));
		}

		// Button styling
		if (button1 != null) {
			int[] buttonColors = { 
				Color.parseColor("#3B82F6"), 
				Color.parseColor("#2563EB") 
			};
			android.graphics.drawable.GradientDrawable buttonBg = new android.graphics.drawable.GradientDrawable(
				android.graphics.drawable.GradientDrawable.Orientation.TL_BR, 
				buttonColors
			);
			buttonBg.setCornerRadius(12);
			button1.setElevation(4);
			button1.setBackground(buttonBg);
			button1.setPadding(16, 12, 16, 12);
			button1.setTextColor(Color.WHITE);
		}

		// Apply saved preferences
		if (save != null) {
			if (save.getString("userr", "").equals("")) {
				edittext1.setText("");
				edittext2.setText("");
			} else {
				edittext1.setText(save.getString("userr", ""));
				edittext2.setText(save.getString("pass", ""));
			}
		}
	}

	public void _INJECT() {
		Toast.makeText(getApplicationContext(),"Login Successful.!", 0).show();
	}

	@Deprecated
	public void showMessage(String _s) {
		Toast.makeText(getApplicationContext(), _s, Toast.LENGTH_SHORT).show();
	}

	@Deprecated
	public int getLocationX(View _v) {
		int _location[] = new int[2];
		_v.getLocationInWindow(_location);
		return _location[0];
	}

	@Deprecated
	public int getLocationY(View _v) {
		int _location[] = new int[2];
		_v.getLocationInWindow(_location);
		return _location[1];
	}

	@Deprecated
	public int getRandom(int _min, int _max) {
		Random random = new Random();
		return random.nextInt(_max - _min + 1) + _min;
	}

	@Deprecated
	public ArrayList<Double> getCheckedItemPositionsToArray(ListView _list) {
		ArrayList<Double> _result = new ArrayList<Double>();
		SparseBooleanArray _arr = _list.getCheckedItemPositions();
		for (int _iIdx = 0; _iIdx < _arr.size(); _iIdx++) {
			if (_arr.valueAt(_iIdx))
				_result.add((double)_arr.keyAt(_iIdx));
		}
		return _result;
	}

	@Deprecated
	public float getDip(int _input) {
		return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, _input, getResources().getDisplayMetrics());
	}

	@Deprecated
	public int getDisplayWidthPixels() {
		return getResources().getDisplayMetrics().widthPixels;
	}

	@Deprecated
	public int getDisplayHeightPixels() {
		return getResources().getDisplayMetrics().heightPixels;
	}

	void Init() {
		SharedPreferences sp=getApplicationContext().getSharedPreferences("espValue", Context.MODE_PRIVATE);
		SharedPreferences.Editor ed= sp.edit();
		ed.putInt("fps",30);
		ed.putBoolean("Box",true);
		ed.putBoolean("Line",true);
		ed.putBoolean("Distance",false);
		ed.putBoolean("Health",false);
		ed.putBoolean("Name",false);
		ed.putBoolean("Head Position",false);
		ed.putBoolean("Back Mark",false);
		ed.putBoolean("Skelton",false);
		ed.putBoolean("Grenade Warning",false);
		ed.putBoolean("Enemy Weapon",false);
		ed.apply();
	}
	
	boolean isConfigExist() {
		SharedPreferences sp=getApplicationContext().getSharedPreferences("espValue", Context.MODE_PRIVATE);
		return sp.contains("fps");
	}
}

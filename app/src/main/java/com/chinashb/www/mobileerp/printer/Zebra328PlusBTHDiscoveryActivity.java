package com.chinashb.www.mobileerp.printer;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.R;

import java.util.ArrayList;

/**
 * ZR328 Plus 蓝牙打印机查找：已配对 + 附近可发现的打印机。
 * 不用原来的 BTHDiscoveryActivity，因为那个只认固定类型码，会漏掉 ZR328 Plus。
 */
public class Zebra328PlusBTHDiscoveryActivity extends BaseActivity {
    public static final String EXTRA_DEVICE_ADDRESS = "printerMACAddress";
    private static final int MAX_DISCOVERY_RETRY_COUNT = 5;
    private static final int REQUEST_DISCOVERY_PERMISSION = 0x3303;
    private static final String PERMISSION_BLUETOOTH_SCAN = "android.permission.BLUETOOTH_SCAN";
    private static final String PERMISSION_BLUETOOTH_CONNECT = "android.permission.BLUETOOTH_CONNECT";
    private static final String TAG = "Zebra328Discovery";

    private BluetoothAdapter bluetoothAdapter;
    private ArrayAdapter<String> devicesArrayAdapter;
    private TextView discoveryTextTips;
    private Button discoveryButton;
    private final ArrayList<BluetoothDevice> printerDevices = new ArrayList<>();
    private BluetoothDevice pendingPairingDevice;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable delayedDiscoveryRunnable;
    private int discoveryRetryCount;
    private boolean discoveryFailureShown;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null && isPrinterDevice(device)) {
                    addPrinterDevice(device);
                    discoveryTextTips.setText(R.string.discovery_printer_list);
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                updateDiscoveryState(false);
                discoveryTextTips.setText(devicesArrayAdapter.getCount() == 0
                        ? getString(R.string.not_find_printer)
                        : getString(R.string.discovery_printer_list));
                if (devicesArrayAdapter.getCount() == 0) {
                    Toast.makeText(Zebra328PlusBTHDiscoveryActivity.this, R.string.not_find_printer, Toast.LENGTH_SHORT).show();
                }
            } else if (BluetoothDevice.ACTION_BOND_STATE_CHANGED.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                int bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR);
                if (device != null && bondState == BluetoothDevice.BOND_BONDED) {
                    addPrinterDevice(device);
                    Toast.makeText(Zebra328PlusBTHDiscoveryActivity.this, "配对成功，请选择打印机", Toast.LENGTH_SHORT).show();
                    if (pendingPairingDevice != null
                            && pendingPairingDevice.getAddress().equals(device.getAddress())) {
                        pendingPairingDevice = null;
                        returnSelectedDevice(device);
                    }
                } else if (device != null && bondState == BluetoothDevice.BOND_NONE
                        && pendingPairingDevice != null
                        && pendingPairingDevice.getAddress().equals(device.getAddress())) {
                    pendingPairingDevice = null;
                }
            } else if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
                int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                if (state == BluetoothAdapter.STATE_ON
                        && bluetoothAdapter != null
                        && !bluetoothAdapter.isDiscovering()) {
                    scheduleDiscoveryRetry(500);
                }
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_INDETERMINATE_PROGRESS);
        setContentView(R.layout.activity_print_discovery_layout);

        ListView listViewPrinterDevice = findViewById(R.id.listPrinterDevices);
        devicesArrayAdapter = new ArrayAdapter<>(this, R.layout.item_print_device_name);
        listViewPrinterDevice.setAdapter(devicesArrayAdapter);
        listViewPrinterDevice.setOnItemClickListener((av, v, position, id) -> {
            if (position < 0 || position >= printerDevices.size()) {
                return;
            }
            BluetoothDevice device = printerDevices.get(position);
            if (bluetoothAdapter != null) {
                bluetoothAdapter.cancelDiscovery();
            }
            if (device.getBondState() == BluetoothDevice.BOND_BONDED) {
                returnSelectedDevice(device);
            } else {
                boolean startBond = false;
                try {
                    startBond = device.createBond();
                } catch (Exception e) {
                    Toast.makeText(this, "无法发起配对：" + e.getMessage(), Toast.LENGTH_LONG).show();
                }
                if (startBond) {
                    pendingPairingDevice = device;
                }
                Toast.makeText(this,
                        startBond ? "已发起配对，请在系统弹窗中确认" : "无法发起配对",
                        Toast.LENGTH_SHORT).show();
            }
        });

        discoveryButton = findViewById(R.id.btnBluetoothDiscovery);
        discoveryButton.setOnClickListener(view -> {
            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
                initBluetoothAdapter();
                return;
            }
            discoveryAllBTHPrinterDevices();
        });

        discoveryTextTips = findViewById(R.id.discoveryTextTips);

        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        registerReceiver(receiver, filter);
        filter = new IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        registerReceiver(receiver, filter);
        filter = new IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        registerReceiver(receiver, filter);
        filter = new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED);
        registerReceiver(receiver, filter);

        initBluetoothAdapter();
        if (savedInstanceState == null
                && bluetoothAdapter != null
                && bluetoothAdapter.isEnabled()) {
            scheduleDiscoveryRetry(300);
        }
    }

    private void returnSelectedDevice(BluetoothDevice device) {
        if (bluetoothAdapter != null) {
            bluetoothAdapter.cancelDiscovery();
        }
        Intent intent = new Intent();
        intent.putExtra(EXTRA_DEVICE_ADDRESS, device.getAddress());
        setResult(Activity.RESULT_OK, intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelDelayedDiscovery();
        if (bluetoothAdapter != null) {
            bluetoothAdapter.cancelDiscovery();
        }
        try {
            unregisterReceiver(receiver);
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == BTHDiscoveryActivity.REQUEST_ENABLE_BT && resultCode == RESULT_OK) {
            initBluetoothAdapter();
            scheduleDiscoveryRetry(500);
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_DISCOVERY_PERMISSION) {
            if (hasDiscoveryPermission()) {
                discoveryRetryCount = 0;
                discoveryFailureShown = false;
                discoveryTextTips.setText("权限已授予，正在准备扫描...");
                scheduleDiscoveryRetry(300);
            } else {
                updateDiscoveryState(false);
                discoveryTextTips.setText("蓝牙扫描权限未全部授予，请到系统设置允许");
                Toast.makeText(this, "蓝牙扫描权限未全部授予，请到系统设置允许",
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private void initBluetoothAdapter() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            Toast.makeText(this, R.string.bluetooth_not_support, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!bluetoothAdapter.isEnabled()) {
            updateDiscoveryState(false);
            discoveryTextTips.setText(R.string.paired_printer_list);
            Intent enableIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableIntent, BTHDiscoveryActivity.REQUEST_ENABLE_BT);
        } else {
            devicesArrayAdapter.clear();
            printerDevices.clear();
            updateDiscoveryState(false);
            discoveryTextTips.setVisibility(View.VISIBLE);
            discoveryTextTips.setText("蓝牙已开启");
        }
    }

    private void discoveryAllBTHPrinterDevices() {
        cancelDelayedDiscovery();
        startDiscoveryAttempt(true);
    }

    private void startDiscoveryAttempt(boolean resetRetryCount) {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            initBluetoothAdapter();
            return;
        }
        if (!hasDiscoveryPermission()) {
            requestDiscoveryPermission();
            return;
        }
        if (bluetoothAdapter.getState() != BluetoothAdapter.STATE_ON) {
            Log.i(TAG, "Bluetooth state is " + bluetoothAdapter.getState() + ", waiting for STATE_ON");
            scheduleDiscoveryRetry(700);
            return;
        }
        if (Build.VERSION.SDK_INT < 31 && !isLocationServiceEnabled()) {
            Log.i(TAG, "Location service is disabled, waiting for user to enable location");
            updateDiscoveryState(false);
            discoveryTextTips.setText("请打开系统定位服务后重新查找打印机");
            Toast.makeText(this, "请打开系统定位服务后重新查找打印机",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (resetRetryCount) {
            discoveryRetryCount = 0;
            discoveryFailureShown = false;
        }
        updateDiscoveryState(true);
        discoveryTextTips.setVisibility(View.VISIBLE);
        discoveryTextTips.setText(getString(R.string.scanning));
        devicesArrayAdapter.clear();
        printerDevices.clear();
        if (bluetoothAdapter.isDiscovering()) {
            bluetoothAdapter.cancelDiscovery();
            scheduleDiscoveryRetry(450);
            return;
        }
        try {
            boolean started = bluetoothAdapter.startDiscovery();
            if (started) {
                discoveryRetryCount = 0;
                discoveryFailureShown = false;
            } else {
                Log.i(TAG, "startDiscovery returned false, state=" + bluetoothAdapter.getState());
                scheduleDiscoveryRetry(Math.min(2000, 400 + discoveryRetryCount * 300L));
            }
        } catch (SecurityException e) {
            Log.e(TAG, "startDiscovery SecurityException", e);
            updateDiscoveryState(false);
            discoveryTextTips.setText("缺少蓝牙扫描权限，正在重新申请...");
            requestDiscoveryPermission();
        }
    }

    private void scheduleDiscoveryRetry(long delayMillis) {
        cancelDelayedDiscovery();
        if (discoveryRetryCount >= MAX_DISCOVERY_RETRY_COUNT) {
            updateDiscoveryState(false);
            discoveryTextTips.setText("无法开始扫描，请确认定位和蓝牙权限后重试");
            if (!discoveryFailureShown) {
                discoveryFailureShown = true;
                Toast.makeText(this, "无法开始扫描，请确认定位和蓝牙权限后重试",
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        discoveryRetryCount++;
        updateDiscoveryState(true);
        discoveryTextTips.setText("正在准备扫描...");
        delayedDiscoveryRunnable = () -> {
            delayedDiscoveryRunnable = null;
            startDiscoveryAttempt(false);
        };
        mainHandler.postDelayed(delayedDiscoveryRunnable, delayMillis);
    }

    private boolean hasDiscoveryPermission() {
        boolean granted = ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH)
                == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADMIN)
                == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        if (Build.VERSION.SDK_INT >= 31) {
            granted &= ContextCompat.checkSelfPermission(this, PERMISSION_BLUETOOTH_CONNECT)
                    == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(this, PERMISSION_BLUETOOTH_SCAN)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return granted;
    }

    private boolean isLocationServiceEnabled() {
        LocationManager locationManager =
                (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) {
            return false;
        }
        try {
            return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                    || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Exception e) {
            return false;
        }
    }

    private void requestDiscoveryPermission() {
        ArrayList<String> permissions = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH)
                != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.BLUETOOTH);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADMIN)
                != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.BLUETOOTH_ADMIN);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            if (ContextCompat.checkSelfPermission(this, PERMISSION_BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {
                permissions.add(PERMISSION_BLUETOOTH_CONNECT);
            }
            if (ContextCompat.checkSelfPermission(this, PERMISSION_BLUETOOTH_SCAN)
                    != PackageManager.PERMISSION_GRANTED) {
                permissions.add(PERMISSION_BLUETOOTH_SCAN);
            }
        }
        if (!permissions.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissions.toArray(new String[0]), REQUEST_DISCOVERY_PERMISSION);
        }
    }

    private void cancelDelayedDiscovery() {
        if (delayedDiscoveryRunnable != null) {
            mainHandler.removeCallbacks(delayedDiscoveryRunnable);
            delayedDiscoveryRunnable = null;
        }
    }

    private void updateDiscoveryState(boolean scanning) {
        setProgressBarIndeterminateVisibility(scanning);
        if (discoveryButton != null) {
            discoveryButton.setEnabled(!scanning);
            discoveryButton.setText(scanning ? getString(R.string.scanning) : getString(R.string.discovery_printer));
        }
    }

    private void addPrinterDevice(BluetoothDevice device) {
        if (!printerDevices.contains(device)) {
            printerDevices.add(device);
            String name = TextUtils.isEmpty(device.getName()) ? "未知设备" : device.getName();
            devicesArrayAdapter.add(name + "\n" + device.getAddress());
        }
    }

    private boolean isPrinterDevice(BluetoothDevice device) {
        BluetoothClass bluetoothClass = device.getBluetoothClass();
        if (bluetoothClass != null) {
            int major = bluetoothClass.getMajorDeviceClass();
            if (major == BluetoothClass.Device.Major.IMAGING
                    || major == BluetoothClass.Device.Major.PERIPHERAL) {
                return true;
            }
        }
        String name = device.getName();
        if (!TextUtils.isEmpty(name)) {
            String lower = name.toLowerCase();
            return lower.contains("zebra")
                    || lower.contains("zr")
                    || lower.contains("printer")
                    || name.contains("打印");
        }
        return false;
    }

}

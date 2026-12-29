package com.chinashb.www.mobileerp.commonactivity;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import com.chinashb.www.mobileerp.BaseActivity;

/** Codex by - John - 2026-12-27 - 独立验证蓝牙键盘扫码，不访问业务接口。 */
public class ScannerTestActivity extends BaseActivity {
    // Codex by - John - 2026-12-29 - 实体键盘设置入口因手机系统而异，找不到时打开输入法设置。
    private static final String HARD_KEYBOARD_SETTINGS = "android.settings.HARD_KEYBOARD_SETTINGS";
    private final ScanKeyBuffer buffer = new ScanKeyBuffer();
    private boolean bufferMode = true;
    private long firstTextAt = -1;
    private long lastTextAt;
    private LinearLayout page;
    private EditText textInput;
    private RadioGroup modes;
    private int textModeId;
    private TextView status;
    private TextView result;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(12), dp(16), dp(20));
        page.setFocusableInTouchMode(true);
        scroll.addView(page);
        setContentView(scroll);

        Button back = new Button(this);
        back.setText("‹ 返回");
        back.setOnClickListener(view -> finish());
        page.addView(back, new LinearLayout.LayoutParams(-2, -2));
        TextView title = addLabel("蓝牙扫码测试", 22);
        title.setTypeface(null, Typeface.BOLD);

        modes = new RadioGroup(this);
        modes.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton buffered = addMode(modes, "整码缓冲");
        RadioButton text = addMode(modes, "文本对照");
        textModeId = text.getId();
        page.addView(modes);

        textInput = new EditText(this);
        textInput.setHint("接收扫码结果");
        textInput.setSingleLine(true);
        textInput.setInputType(InputType.TYPE_CLASS_TEXT);
        textInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        textInput.setSaveEnabled(false);
        page.addView(textInput);
        textInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() == 0) {
                    firstTextAt = -1;
                } else {
                    lastTextAt = SystemClock.uptimeMillis();
                    if (firstTextAt < 0) {
                        firstTextAt = lastTextAt;
                    }
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        textInput.setOnEditorActionListener((view, action, event) -> {
            if ((event == null && action == EditorInfo.IME_ACTION_DONE)
                    || (event != null && isEnter(event.getKeyCode()))) {
                if (event == null || event.getAction() == KeyEvent.ACTION_UP) {
                    showTextSample();
                }
                return true;
            }
            return false;
        });

        status = addLabel("", 16);
        result = addLabel("", 17);
        result.setTypeface(Typeface.MONOSPACE);
        result.setTextIsSelectable(true);
        addButton("显示软键盘", this::showTextKeyboard);
        addButton("切换输入法", this::showImePicker);
        addButton("实体键盘设置", this::openKeyboardSettings);
        Button clear = new Button(this);
        clear.setText("清空");
        clear.setOnClickListener(view -> resetSample());
        page.addView(clear, new LinearLayout.LayoutParams(-2, -2));

        modes.setOnCheckedChangeListener((group, checkedId) -> setBufferMode(checkedId != text.getId()));
        modes.check(buffered.getId());
    }

    private void setBufferMode(boolean enabled) {
        bufferMode = enabled;
        resetSample();
        textInput.setVisibility(enabled ? View.GONE : View.VISIBLE);
        if (enabled) {
            InputMethodManager ime = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (ime != null) {
                ime.hideSoftInputFromWindow(page.getWindowToken(), 0);
            }
            // 缓冲模式不聚焦EditText，让外接键盘事件在此页直接进入缓冲。
            page.requestFocus();
        } else {
            textInput.requestFocus();
        }
    }

    // 软键盘操作统一进入文本对照；缓冲模式不经过输入法。
    private void focusTextInput() {
        modes.check(textModeId);
        textInput.requestFocus();
    }

    private void showTextKeyboard() {
        focusTextInput();
        textInput.post(() -> {
            InputMethodManager ime = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (!bufferMode && ime != null) {
                ime.showSoftInput(textInput, InputMethodManager.SHOW_IMPLICIT);
            }
        });
        status.setText("外接键盘时未弹出软键盘，可在实体键盘设置中打开屏幕键盘");
    }

    private void showImePicker() {
        focusTextInput();
        InputMethodManager ime = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (ime != null) {
            ime.showInputMethodPicker();
        }
    }

    private void openKeyboardSettings() {
        try {
            startActivity(new Intent(HARD_KEYBOARD_SETTINGS));
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
            } catch (ActivityNotFoundException unavailable) {
                status.setText("当前系统没有开放键盘设置入口");
            }
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (!bufferMode || status == null || !isHardwareKeyboard(event)) {
            return super.dispatchKeyEvent(event);
        }
        int key = event.getKeyCode();
        if (isEnter(key) || key == KeyEvent.KEYCODE_TAB) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0
                    && buffer.hasPending()) {
                // KeyEvent时间衡量系统收到逐键事件的节奏；当前时间衡量结束键到应用的延迟。
                long dispatchDelay = Math.max(0, SystemClock.uptimeMillis() - event.getEventTime());
                ScanKeyBuffer.Scan scan = buffer.finish(event.getEventTime());
                if (scan == null) {
                    status.setText("本次输入超时或过长，未接收");
                    result.setText("");
                } else {
                    showSample(scan.text, scan.durationMs);
                    status.append("\n最大键间隔 " + scan.maxGapMs + " ms，"
                            + (key == KeyEvent.KEYCODE_TAB ? "Tab" : "回车") + "等待 "
                            + scan.terminatorGapMs + " ms，应用接收延迟 " + dispatchDelay + " ms");
                }
            }
            return true;
        }
        int codePoint = event.getUnicodeChar();
        if (!Character.isValidCodePoint(codePoint) || codePoint == 0 || Character.isISOControl(codePoint)) {
            return super.dispatchKeyEvent(event);
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            // 只有扫描开始/结束更新页面，中间的键直接进入缓冲，不触发输入法或逐字重绘。
            if (!buffer.hasPending()) {
                status.setText("收到外接键盘按键：" + event.getDevice().getName());
            }
            buffer.append(codePoint, event.getEventTime());
        }
        return true;
    }

    private static boolean isHardwareKeyboard(KeyEvent event) {
        InputDevice device = event.getDevice();
        return device != null && !device.isVirtual()
                && (event.getFlags() & KeyEvent.FLAG_SOFT_KEYBOARD) == 0
                && (event.getSource() & InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD;
    }

    private static boolean isEnter(int key) {
        return key == KeyEvent.KEYCODE_ENTER || key == KeyEvent.KEYCODE_NUMPAD_ENTER;
    }

    private void showTextSample() {
        String text = textInput.getText().toString();
        if (!text.isEmpty() && firstTextAt >= 0) {
            showSample(text, Math.max(0, lastTextAt - firstTextAt));
            textInput.setText("");
        }
    }

    private void showSample(String text, long durationMs) {
        status.setText(text.codePointCount(0, text.length()) + " 字符 · " + durationMs + " ms");
        result.setText(text);
    }

    private void resetSample() {
        buffer.clear();
        textInput.setText("");
        firstTextAt = -1;
        status.setText("等待扫码");
        result.setText("");
    }

    private TextView addLabel(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setPadding(0, dp(8), 0, dp(8));
        page.addView(view);
        return view;
    }

    private void addButton(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(view -> action.run());
        page.addView(button, new LinearLayout.LayoutParams(-2, -2));
    }

    private RadioButton addMode(RadioGroup group, String label) {
        RadioButton mode = new RadioButton(this);
        mode.setId(View.generateViewId());
        mode.setText(label);
        group.addView(mode, new RadioGroup.LayoutParams(0, -2, 1));
        return mode;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

package com.chinashb.www.mobileerp.commonactivity;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.SystemClock;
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
    private final ScanKeyBuffer buffer = new ScanKeyBuffer();
    private boolean bufferMode = true;
    private long firstTextAt = -1;
    private long lastTextAt;
    private LinearLayout page;
    private EditText textInput;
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

        RadioGroup modes = new RadioGroup(this);
        modes.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton buffered = addMode(modes, "整码缓冲");
        RadioButton text = addMode(modes, "文本对照");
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
            if (event == null && action == EditorInfo.IME_ACTION_DONE
                    || event != null && isEnter(event.getKeyCode())) {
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

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (!bufferMode || status == null || !isHardwareKeyboard(event)) {
            return super.dispatchKeyEvent(event);
        }
        int key = event.getKeyCode();
        if (isEnter(key)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0
                    && buffer.hasPending()) {
                ScanKeyBuffer.Scan scan = buffer.finish(event.getEventTime());
                if (scan == null) {
                    status.setText("本次输入超时或过长，未接收");
                    result.setText("");
                } else {
                    showSample(scan.text, scan.durationMs);
                }
            }
            return true;
        }
        int codePoint = event.getUnicodeChar();
        if (!Character.isValidCodePoint(codePoint) || codePoint == 0 || Character.isISOControl(codePoint)) {
            return super.dispatchKeyEvent(event);
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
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

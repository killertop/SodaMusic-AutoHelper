package local.soda.helper;

import android.accessibilityservice.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;

public class Helper extends AccessibilityService {
  static Helper self;
  Handler h = new Handler(Looper.getMainLooper());
  Detect d = new Detect();
  WindowManager wm;
  LinearLayout bar;
  TextView state;
  Button toggle;
  boolean active;
  int version, count, last, pending, retries;
  long since;
  boolean backUsed;

  protected void onServiceConnected() {
    wm = getSystemService(WindowManager.class);
    try {
      for (int i = 0; i < Detect.names.length; i++)
        try (java.io.InputStream f = getAssets().open(Detect.names[i] + ".png")) {
          Bitmap b = BitmapFactory.decodeStream(f);
          int w = b.getWidth(), n = b.getHeight();
          d.refs[i] = new int[w * n];
          b.getPixels(d.refs[i], 0, w, 0, 0, w, n);
          b.recycle();
        }
    } catch (Exception e) {
      return;
    }
    self = this;
  }

  boolean ok() {
    AccessibilityNodeInfo root = getRootInActiveWindow();
    return root != null
        && "com.luna.music".contentEquals(String.valueOf(root.getPackageName()))
        && !getSystemService(android.app.KeyguardManager.class).isKeyguardLocked();
  }

  void show() {
    if (bar != null) return;
    bar = new LinearLayout(this);
    bar.setOrientation(1);
    bar.setBackgroundColor(0xee123b39);
    state = new TextView(this);
    state.setTextColor(Color.WHITE);
    state.setPadding(12, 10, 12, 10);
    state.setText("汽水助手");
    bar.addView(state);
    toggle = new Button(this);
    toggle.setText("开始");
    bar.addView(toggle);
    toggle.setOnClickListener(
        v -> {
          if (active) {
            pause("已暂停");
            return;
          }
          if (!ok()) {
            state.setText("请切到汽水音乐");
            return;
          }
          active = true;
          count = last = pending = retries = 0;
          backUsed = false;
          since = SystemClock.elapsedRealtime();
          toggle.setText("暂停");
          tick(100);
        });
    Button close = new Button(this);
    close.setText("停止并隐藏");
    close.setOnClickListener(v -> hide());
    bar.addView(close);
    WindowManager.LayoutParams p =
        new WindowManager.LayoutParams(
            -2,
            -2,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
    p.gravity = Gravity.LEFT | Gravity.TOP;
    p.y = wm.getCurrentWindowMetrics().getBounds().height() / 9;
    wm.addView(bar, p);
  }

  void pause(String s) {
    version++;
    active = false;
    h.removeCallbacksAndMessages(null);
    if (bar != null) {
      state.setText(s);
      toggle.setText("开始");
    }
  }

  void hide() {
    pause("");
    if (bar != null) {
      wm.removeView(bar);
      bar = null;
    }
  }

  public void onDestroy() {
    hide();
    self = null;
    super.onDestroy();
  }

  public void onInterrupt() {
    pause("中断");
  }

  public void onAccessibilityEvent(AccessibilityEvent e) {
    if (active && !ok()) {
      int id = version;
      h.postDelayed(
          () -> {
            if (active && version == id && !ok()) pause("已离开或遮挡");
          },
          650);
    }
  }

  void tick(long delay) {
    h.postDelayed(
        () -> {
          if (!active) return;
          if (!ok()) {
            pause("已离开");
            return;
          }
          if (SystemClock.elapsedRealtime() - since > 120000) {
            pause("等待超时");
            return;
          }
          int id = version;
          takeScreenshot(
              0,
              getMainExecutor(),
              new TakeScreenshotCallback() {
                public void onFailure(int code) {
                  if (id == version) pause("截图失败 " + code);
                }

                public void onSuccess(ScreenshotResult r) {
                  try (android.hardware.HardwareBuffer buf = r.getHardwareBuffer()) {
                    if (id != version || !active) return;
                    Bitmap hw = Bitmap.wrapHardwareBuffer(buf, r.getColorSpace());
                    int w = hw.getWidth(), height = hw.getHeight();
                    if (Math.abs(height * 610.0 / w - 1328) > 5) {
                      hw.recycle();
                      pause("请用原屏竖屏");
                      return;
                    }
                    Bitmap b = Bitmap.createScaledBitmap(hw, 610, 1328, true);
                    Bitmap s = b.copy(Bitmap.Config.ARGB_8888, false);
                    if (b != hw) b.recycle();
                    hw.recycle();
                    int[] px = new int[610 * 1328];
                    s.getPixels(px, 0, 610, 0, 0, 610, 1328);
                    s.recycle();
                    step(d.run(px), w, height);
                  } catch (Exception e) {
                    pause("画面读取失败");
                  }
                }
              });
        },
        delay);
  }

  void step(int a, int w, int height) {
    if (!ok()) {
      pause("已离开");
      return;
    }
    if ((a == 6 || a == 5 || a == 4 || a == 2) && pending != a) {
      pending = a;
      tick(550);
      return;
    }
    pending = 0;
    long elapsed = SystemClock.elapsedRealtime() - since;
    if (a == 6) {
      if (backUsed) {
        if (elapsed > 5000) pause("请手动关闭浮窗");
        else tick(700);
        return;
      }
      if (!performGlobalAction(GLOBAL_ACTION_BACK)) {
        pause("请手动关闭浮窗");
        return;
      }
      state.setText("尝试关闭浮窗");
      last = 6;
      backUsed = true;
      since = SystemClock.elapsedRealtime();
      tick(1500);
      return;
    }
    if (a == 2 && last == 2 && elapsed >= 3500) {
      if (retries >= 2) {
        pause("请手动关闭广告");
        return;
      }
      retries++;
    } else if (a == 0 || a == last) {
      state.setText("已点 " + count + " 次");
      tick(700);
      return;
    }
    int x = a == 4 ? 574 : a == 2 ? 557 : 305,
        y = a == 5 ? 1253 : a == 4 ? 117 : a == 1 ? 1092 : a == 2 ? 102 : 733;
    Path path = new Path();
    path.moveTo(w * x / 610f, height * y / 1328f);
    if (!dispatchGesture(
        new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path, 0, 65))
            .build(),
        null,
        null)) {
      pause("点击失败");
      return;
    }
    if (a != 2) retries = 0;
    last = a;
    since = SystemClock.elapsedRealtime();
    state.setText(a == 5 ? "退出不看了" : a == 4 ? "退出直播" : a == 1 ? "关闭优惠券" : a == 2 ? "关闭广告" : "领取奖励");
    if (a == 3) {
      count++;
      backUsed = false;
    }
    tick(1250);
  }
}

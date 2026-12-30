package local.soda.helper;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class Main extends Activity {
  static final int ink = 0xff102e33, muted = 0xff50696c, teal = 0xff00766a, mint = 0xff8af5d6;
  static final String[][] guides = {
    {"小米 / Redmi / POCO", "xiaomi|redmi|poco", "更多设置 → 无障碍", "已下载的应用"},
    {"OPPO / 一加 / realme", "oppo|oneplus|realme", "其他设置或辅助功能与便捷 → 无障碍", "下载的应用"},
    {"vivo / iQOO", "vivo|iqoo", "快捷与辅助 → 无障碍", "已下载的服务"},
    {"华为 / 荣耀", "huawei|honor", "辅助功能 → 无障碍", "已安装的服务或下载的服务"},
    {"三星 Galaxy", "samsung", "辅助功能", "已安装的应用程序"},
    {"原生 Android / 其他", ".*", "无障碍（部分机型称辅助功能）", "已下载的应用或已安装的服务"}
  };
  TextView status, action, selector, one, two;
  int selected;

  int dp(int n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }

  GradientDrawable bg(int c, int radius) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(c);
    g.setCornerRadius(dp(radius));
    return g;
  }

  void pad(View v, int x, int y) {
    v.setPadding(dp(x), dp(y), dp(x), dp(y));
  }

  void add(LinearLayout l, View v, int top) {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.topMargin = dp(top);
    l.addView(v, p);
  }

  LinearLayout box(boolean row) {
    LinearLayout l = new LinearLayout(this);
    l.setOrientation(row ? 0 : 1);
    l.setGravity(Gravity.CENTER_VERTICAL);
    return l;
  }

  TextView txt(String s, int size, int color, boolean bold) {
    TextView t = new TextView(this);
    t.setText(s);
    t.setTextSize(size);
    t.setTextColor(color);
    t.setIncludeFontPadding(false);
    t.setLineSpacing(dp(3), 1);
    if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
    return t;
  }

  void tap(TextView v, int c, View.OnClickListener f) {
    v.setBackground(
        new RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x24007969), bg(c, 15), null));
    v.setMinHeight(dp(48));
    v.setGravity(Gravity.CENTER_VERTICAL);
    pad(v, 14, 10);
    v.setOnClickListener(f);
  }

  TextView step(LinearLayout l, int n, String s) {
    LinearLayout row = box(true);
    row.setGravity(Gravity.TOP);
    TextView num = txt("" + n, 13, teal, true);
    num.setBackground(bg(0xffe1f7ef, 15));
    num.setGravity(Gravity.CENTER);
    row.addView(num, dp(24), dp(24));
    TextView label = txt(s, 15, ink, false);
    label.setPadding(dp(11), dp(1), 0, 0);
    row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
    add(l, row, 14);
    return label;
  }

  void select(int i) {
    selected = i;
    String[] g = guides[i];
    selector.setText(g[0] + "   ▾");
    one.setText("设置 → " + g[2] + "。");
    two.setText("在「" + g[3] + "」里找到「汽水点击助手」。");
  }

  void indicator(TextView t, boolean open) {
    t.setCompoundDrawablesRelativeWithIntrinsicBounds(
        null,
        null,
        new Drawable() {
          public int getIntrinsicWidth() {
            return dp(17);
          }

          public int getIntrinsicHeight() {
            return dp(17);
          }

          public void draw(Canvas c) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setStrokeWidth(dp(2));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(teal);
            float h = getBounds().width() / 2f;
            c.drawLine(3, h, 2 * h - 3, h, p);
            if (!open) c.drawLine(h, 3, h, 2 * h - 3, p);
          }

          public void setAlpha(int a) {}

          public void setColorFilter(ColorFilter f) {}

          public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
          }
        },
        null);
    t.setCompoundDrawablePadding(dp(8));
    t.setStateDescription(open ? "已展开" : "已收起");
  }

  void faq(LinearLayout l, String q, String a) {
    TextView title = txt(q, 15, ink, true), detail = txt(a, 14, muted, false);
    indicator(title, false);
    pad(detail, 14, 10);
    detail.setVisibility(View.GONE);
    tap(
        title,
        Color.WHITE,
        v -> {
          boolean open = detail.getVisibility() == View.GONE;
          detail.setVisibility(open ? View.VISIBLE : View.GONE);
          indicator(title, open);
          if (open)
            detail.post(
                () ->
                    detail.requestRectangleOnScreen(
                        new Rect(0, 0, detail.getWidth(), detail.getHeight())));
        });
    add(l, title, 8);
    add(l, detail, 0);
  }

  public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().setDecorFitsSystemWindows(false);
    getWindow().setStatusBarColor(0);
    getWindow().setNavigationBarColor(0);
    ScrollView sc = new ScrollView(this);
    sc.setVerticalScrollBarEnabled(false);
    sc.setOnApplyWindowInsetsListener(
        (v, in) -> {
          Insets x =
              in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
          v.setPadding(x.left, x.top, x.right, x.bottom);
          return in;
        });
    LinearLayout root = box(false);
    pad(root, 18, 20);
    sc.addView(root);
    LinearLayout head = box(true);
    ImageView icon = new ImageView(this);
    icon.setImageResource(R.drawable.mark);
    icon.setBackground(bg(0xff103b40, 13));
    head.addView(icon, dp(40), dp(40));
    TextView name = txt("汽水点击助手", 21, ink, true);
    pad(name, 11, 0);
    head.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
    head.addView(txt("v0.7", 13, muted, true));
    add(root, head, 0);
    LinearLayout hero = box(false);
    GradientDrawable grad =
        new GradientDrawable(
            GradientDrawable.Orientation.TL_BR, new int[] {0xff102d38, 0xff105553});
    grad.setCornerRadius(dp(25));
    hero.setBackground(grad);
    pad(hero, 20, 20);
    status = txt("", 23, Color.WHITE, true);
    add(hero, status, 0);
    add(hero, txt("助手通过无障碍服务读取屏幕并模拟点击。仅在汽水音乐内识别画面，截图不保存、不上传。", 14, 0xffc8e6e1, false), 10);
    action = txt("", 16, ink, true);
    tap(
        action,
        mint,
        v -> {
          if (Helper.self != null) {
            Helper.self.show();
            Toast.makeText(this, "切到汽水音乐广告页，再点「开始」", Toast.LENGTH_LONG).show();
          } else
            try {
              startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (ActivityNotFoundException e) {
              startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        });
    action.setGravity(Gravity.CENTER);
    add(hero, action, 17);
    add(root, hero, 18);
    LinearLayout card = box(false);
    card.setBackground(bg(Color.WHITE, 23));
    pad(card, 17, 18);
    add(card, txt("按手机品牌查看教程", 18, ink, true), 0);
    selector = txt("", 15, teal, true);
    tap(
        selector,
        0xffeaf7f4,
        v -> {
          String[] opts = new String[guides.length];
          for (int i = 0; i < opts.length; i++) opts[i] = guides[i][0];
          new AlertDialog.Builder(this)
              .setTitle("选择手机品牌")
              .setSingleChoiceItems(
                  opts,
                  selected,
                  (dlg, i) -> {
                    select(i);
                    dlg.dismiss();
                  })
              .show();
        });
    add(card, selector, 12);
    one = step(card, 1, "");
    two = step(card, 2, "");
    step(card, 3, "打开服务开关，阅读提示并允许。只开快捷方式不会启动服务。");
    String brand = (Build.BRAND + " " + Build.MANUFACTURER).toLowerCase(java.util.Locale.ROOT);
    int i = 0;
    while (i < guides.length - 1 && !brand.matches(".*(" + guides[i][1] + ").*")) i++;
    select(b == null ? i : b.getInt("guide", i));
    add(card, txt("菜单因系统而异，可在设置里搜索「无障碍」。", 13, muted, false), 14);
    add(root, card, 14);
    add(root, txt("使用指南", 18, ink, true), 22);
    faq(
        root,
        "授权后怎么开始领取 VIP？",
        "返回首页，点「显示控制条」。打开汽水音乐的领 VIP 活动，播放第一条广告后点「开始」。保持竖屏，首次使用请留意误触。领取结果以活动页为准。");
    faq(
        root,
        "开关变灰或提示「受限制的设置」",
        "仅在确认安装来源可信时，长按桌面图标 → 应用信息 → 右上角菜单 → 允许受限制的设置，再回来开启服务。若没有该选项，请按系统提示操作。");
    faq(root, "为什么会暂停？怎么停止？", "切换应用、截图失败或约两分钟没有新操作时会暂停。回到广告页后点「开始」。点「停止并隐藏」可关闭控制条，停用时请在系统设置中关闭服务。");
    add(root, txt("无需 USB、开发者模式或 Root。适配以小米 17 竖屏为主，其他机型可能误触。请遵守平台活动规则。", 13, muted, false), 18);
    setContentView(sc);
  }

  protected void onSaveInstanceState(Bundle b) {
    super.onSaveInstanceState(b);
    b.putInt("guide", selected);
  }

  void refresh() {
    boolean ready = Helper.self != null;
    status.setText(ready ? "无障碍服务已连接" : "等待开启无障碍服务");
    action.setText(ready ? "显示控制条" : "打开无障碍设置   →");
  }

  protected void onResume() {
    super.onResume();
    refresh();
    action.postDelayed(this::refresh, 900);
  }
}

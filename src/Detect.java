package local.soda.helper;

class Detect {
  int[][] refs = new int[7][];
  static final String[] names = {"done", "exit", "claim", "cross", "coupon", "pale", "small"};
  static final int[][] box = {
    {450, 90, 82, 25},
    {546, 92, 22, 22},
    {249, 713, 112, 39},
    {290, 1076, 30, 32},
    {240, 521, 130, 42},
    {450, 90, 92, 25},
    {546, 92, 22, 22}
  };
  int[] p;

  boolean match(int i) {
    int[] b = box[i];
    int w = b[2], h = b[3];
    for (int dy = -3; dy <= 3; dy++)
      for (int dx = -2; dx <= 2; dx++) {
        int err = 0;
        for (int y = 0; y < h; y++) {
          for (int x = 0; x < w; x++) {
            int a = p[(b[1] + y + dy) * 610 + b[0] + x + dx], r = refs[i][y * w + x];
            err += Math.abs((a & 255) - (r & 255)) + Math.abs((a >> 16 & 255) - (r >> 16 & 255));
          }
          if (err > w * h * 49) break;
        }
        if (err <= w * h * 49) return true;
      }
    return false;
  }

  boolean whiteShape(int i) {
    int[] b = box[i];
    int w = b[2], h = b[3], n = w * h;
    for (int dy = -2; dy <= 2; dy++)
      for (int dx = -2; dx <= 2; dx++) {
        int whites = 0;
        double a = 0, c = 0, aa = 0, cc = 0, ac = 0;
        for (int y = 0; y < h; y++)
          for (int x = 0; x < w; x++) {
            int v = p[(b[1] + y + dy) * 610 + b[0] + x + dx],
                u = (v & 255) + (v >> 8 & 255) + (v >> 16 & 255);
            int r = refs[i][y * w + x] & 255;
            if (u > 570) whites++;
            a += u;
            c += r;
            aa += u * u;
            cc += r * r;
            ac += u * r;
          }
        if (whites > n / 25
            && aa - a * a / n > n * 70 * 70
            && ac - a * c / n > 0.77 * Math.sqrt((aa - a * a / n) * (cc - c * c / n))) return true;
      }
    return false;
  }

  boolean live() {
    int gift = 0, fan = 0;
    for (int y = 1267; y < 1303; y += 2)
      for (int x = 464; x < 505; x += 2) {
        int v = p[y * 610 + x];
        if ((v >> 16 & 255) > 185 && (v >> 8 & 255) < 110 && (v & 255) > 65) gift++;
      }
    if (gift < 85) return false;
    for (int y = 96; y < 138; y += 2)
      for (int x = 110; x < 350; x += 2) {
        int v = p[y * 610 + x];
        if ((v >> 16 & 255) > 215 && (v >> 8 & 255) < 90 && (v & 255) < 140) fan++;
      }
    if (fan < 210) return false;
    int bright = 0, edge = 0;
    for (int j = -8; j <= 8; j++)
      for (int k : new int[] {-1, 1}) {
        int t = (117 + j) * 610 + 574 + j * k;
        bright += p[t] >> 8 & 255;
        edge += Math.min(p[t - 4] >> 8 & 255, p[t + 4] >> 8 & 255);
      }
    return bright > 34 * 193 && bright - edge > 34 * 23;
  }

  int run(int[] pixels) {
    p = pixels;
    if (live()) return 4;
    if (whiteShape(5) && whiteShape(6)) return 2;
    int light = 0;
    for (int x = 100; x < 550; x += 10) if ((p[80 * 610 + x] & 255) > 160) light++;
    if (light > 32 && !whiteShape(0)) return 0;
    if (match(4)) return match(3) ? 1 : 0;
    if (match(2) && (p[735 * 610 + 200] >> 8 & 255) > 150 && (p[820 * 610 + 190] & 255) > 220)
      return 3;
    if ((match(0) && match(1)) || (whiteShape(0) && whiteShape(1))) return 2;
    return 0;
  }
}

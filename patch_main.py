import re
p = "src/com/mi/budsid/MainActivity.java"
s = open(p, encoding="utf-8").read()
s = s.replace("""    private interface OnPickTarget {
        void onPick(Devices.Dev dev);
    }

""", "")
# fix edit index handling
s = s.replace("""    private void showRuleDialog(Rule editing) {
        LinearLayout box""", """    private void showRuleDialog(Rule editing) {
        int editIndex = -1;
        if (editing != null) {
            List<Rule> cur = Prefs.getRules(this);
            for (int i = 0; i < cur.size(); i++) {
                Rule x = cur.get(i);
                if (x.from.equals(editing.from) && x.to.equals(editing.to)
                        && x.mac.equals(editing.mac)) {
                    editIndex = i;
                    break;
                }
            }
        }
        final int editAt = editIndex;
        LinearLayout box""")
s = s.replace("""                    if (editing != null) {
                        int idx = list.indexOf(editing);
                        if (idx >= 0) list.set(idx, r);
                        else list.add(r);
                    } else {
                        list.add(r);
                    }""", """                    if (editAt >= 0 && editAt < list.size()) list.set(editAt, r);
                    else list.add(r);""")
open(p, "w", encoding="utf-8").write(s)
print("patched")

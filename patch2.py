p = r"src\com\mi\budsid\MainActivity.java"
s = open(p, encoding="utf-8").read()
s = s.replace("        enableCard.addView(enableRow);",
              "        enableCard.addView(enableRow, new LinearLayout.LayoutParams(\n                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));")
s = s.replace("        rCard.addView(ruleBox);",
              "        rCard.addView(ruleBox, new LinearLayout.LayoutParams(\n                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));")
s = s.replace("            ruleBox.addView(row);",
              "            ruleBox.addView(row, new LinearLayout.LayoutParams(\n                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));")
s = s.replace("        ruleBox.addView(add);",
              "        ruleBox.addView(add, new LinearLayout.LayoutParams(\n                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));")
open(p, "w", encoding="utf-8").write(s)
print("ok")

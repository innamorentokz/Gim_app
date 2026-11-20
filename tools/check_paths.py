import subprocess
import re

result = subprocess.run(["git", "ls-tree", "-r", "HEAD", "--name-only"], capture_output=True, text=True)
files = [line.strip() for line in result.stdout.splitlines() if line.endswith(".xml") and ("drawable" in line)]

max_len = 0
max_file = None
for path in files:
    content = subprocess.run(["git", "show", f"HEAD:{path}"], capture_output=True, text=True, encoding="utf-8").stdout
    for m in re.finditer(r'pathData="([^"]+)"', content):
        length = len(m.group(1))
        if length > max_len:
            max_len = length
            max_file = path

print(f"Max pathData length in HEAD is {max_len} in {max_file}")

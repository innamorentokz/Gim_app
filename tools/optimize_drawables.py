import re
import glob
import math
import os

token_pattern = re.compile(r'([a-zA-Z]|[-+]?(?:\d*\.\d+|\d+)(?:[eE][-+]?\d+)?)')

def parse_subpaths(tokens):
    subpaths = []
    current_subpath = []
    i = 0
    N = len(tokens)
    current_cmd = None
    
    while i < N:
        t = tokens[i]
        if t.isalpha():
            cmd = t
            i += 1
        else:
            cmd = current_cmd
            
        current_cmd = cmd
        
        if cmd == 'M':
            if current_subpath:
                subpaths.append(current_subpath)
                current_subpath = []
            x = float(tokens[i])
            y = float(tokens[i+1])
            i += 2
            current_subpath.append(('M', (x, y)))
            current_cmd = 'L'
        elif cmd == 'L':
            x = float(tokens[i])
            y = float(tokens[i+1])
            i += 2
            current_subpath.append(('L', (x, y)))
        elif cmd == 'l':
            dx = float(tokens[i])
            dy = float(tokens[i+1])
            i += 2
            current_subpath.append(('l', (dx, dy)))
        elif cmd == 'h':
            dx = float(tokens[i])
            i += 1
            current_subpath.append(('h', (dx,)))
        elif cmd == 'v':
            dy = float(tokens[i])
            i += 1
            current_subpath.append(('v', (dy,)))
        elif cmd == 'c':
            dx1 = float(tokens[i])
            dy1 = float(tokens[i+1])
            dx2 = float(tokens[i+2])
            dy2 = float(tokens[i+3])
            dx = float(tokens[i+4])
            dy = float(tokens[i+5])
            i += 6
            current_subpath.append(('c', (dx1, dy1, dx2, dy2, dx, dy)))
        elif cmd in ('z', 'Z'):
            current_subpath.append(('z', ()))
            current_cmd = None
        else:
            raise ValueError(f"Unknown cmd {cmd}")
            
    if current_subpath:
        subpaths.append(current_subpath)
    return subpaths

def simplify_and_optimize_subpath(sp, dev_thresh=1.4):
    xs, ys = [], []
    cx, cy = 0.0, 0.0
    for cmd, args in sp:
        if cmd in ('M', 'L'):
            cx, cy = args[0], args[1]
            xs.append(cx); ys.append(cy)
        elif cmd == 'l':
            cx += args[0]; cy += args[1]
            xs.append(cx); ys.append(cy)
        elif cmd == 'h':
            cx += args[0]
            xs.append(cx); ys.append(cy)
        elif cmd == 'v':
            cy += args[0]
            xs.append(cx); ys.append(cy)
        elif cmd == 'c':
            xs.append(cx + args[0]); ys.append(cy + args[1])
            xs.append(cx + args[2]); ys.append(cy + args[3])
            cx += args[4]; cy += args[5]
            xs.append(cx); ys.append(cy)
            
    w = max(xs) - min(xs)
    h = max(ys) - min(ys)
    # Filter invisible micro-contours (area < 1.5 sq units on 2048x2048)
    if w * h < 1.5:
        return None
        
    converted_cmds = []
    for cmd, args in sp:
        if cmd == 'c':
            dx1, dy1, dx2, dy2, dx, dy = args
            D = math.hypot(dx, dy)
            if D < dev_thresh:
                if max(math.hypot(dx1, dy1), math.hypot(dx2, dy2)) < dev_thresh:
                    converted_cmds.append(('l', (dx, dy)))
                    continue
            else:
                d1 = abs(dx * dy1 - dy * dx1) / D
                d2 = abs(dx * dy2 - dy * dx2) / D
                if max(d1, d2) < dev_thresh:
                    converted_cmds.append(('l', (dx, dy)))
                    continue
            converted_cmds.append(('c', args))
        elif cmd == 'h':
            converted_cmds.append(('l', (args[0], 0.0)))
        elif cmd == 'v':
            converted_cmds.append(('l', (0.0, args[0])))
        else:
            converted_cmds.append((cmd, args))
            
    # Merge consecutive collinear lines
    merged_cmds = []
    for cmd, args in converted_cmds:
        if not merged_cmds:
            merged_cmds.append((cmd, args))
            continue
        prev_cmd, prev_args = merged_cmds[-1]
        if prev_cmd == 'l' and cmd == 'l':
            pdx, pdy = prev_args
            cdx, cdy = args
            plen = math.hypot(pdx, pdy)
            clen = math.hypot(cdx, cdy)
            if plen < 0.6 and clen < 0.6:
                merged_cmds[-1] = ('l', (pdx + cdx, pdy + cdy))
                continue
            if plen > 1e-4 and clen > 1e-4:
                cross = abs(pdx * cdy - pdy * cdx) / (plen * clen)
                dot = (pdx * cdx + pdy * cdy) / (plen * clen)
                if cross < 0.08 and dot > 0.92:
                    merged_cmds[-1] = ('l', (pdx + cdx, pdy + cdy))
                    continue
        merged_cmds.append((cmd, args))
        
    # Error-compensated rounding to 1 decimal place
    new_cmds = []
    true_x, true_y = 0.0, 0.0
    out_x, out_y = 0.0, 0.0
    
    for cmd, args in merged_cmds:
        if cmd == 'M':
            true_x, true_y = args[0], args[1]
            out_x = round(true_x, 1)
            out_y = round(true_y, 1)
            new_cmds.append(('M', (out_x, out_y)))
        elif cmd == 'L':
            true_x, true_y = args[0], args[1]
            target_x = round(true_x, 1)
            target_y = round(true_y, 1)
            out_x, out_y = target_x, target_y
            new_cmds.append(('L', (out_x, out_y)))
        elif cmd == 'l':
            true_x += args[0]
            true_y += args[1]
            target_x = round(true_x, 1)
            target_y = round(true_y, 1)
            dx = round(target_x - out_x, 1)
            dy = round(target_y - out_y, 1)
            if abs(dx) < 1e-4 and abs(dy) < 1e-4:
                continue
            out_x = target_x
            out_y = target_y
            new_cmds.append(('l', (dx, dy)))
        elif cmd == 'c':
            cp1_x = true_x + args[0]
            cp1_y = true_y + args[1]
            cp2_x = true_x + args[2]
            cp2_y = true_y + args[3]
            true_x += args[4]
            true_y += args[5]
            
            target_x = round(true_x, 1)
            target_y = round(true_y, 1)
            
            dx = round(target_x - out_x, 1)
            dy = round(target_y - out_y, 1)
            
            out_dx1 = round(cp1_x - out_x, 1)
            out_dy1 = round(cp1_y - out_y, 1)
            out_dx2 = round(cp2_x - out_x, 1)
            out_dy2 = round(cp2_y - out_y, 1)
            
            if abs(dx) < 1e-4 and abs(dy) < 1e-4 and abs(out_dx1) < 0.4 and abs(out_dy1) < 0.4 and abs(out_dx2) < 0.4 and abs(out_dy2) < 0.4:
                continue
                
            out_x = target_x
            out_y = target_y
            new_cmds.append(('c', (out_dx1, out_dy1, out_dx2, out_dy2, dx, dy)))
        elif cmd in ('z', 'Z'):
            new_cmds.append(('z', ()))
            
    if len(new_cmds) <= 1:
        return None
    return new_cmds

def format_f(val):
    r = round(val, 1)
    if abs(r - round(r)) < 1e-5:
        return str(int(round(r)))
    return f"{r:.1f}"

def format_subpath(cmds):
    parts = []
    last_cmd = None
    for cmd, args in cmds:
        if cmd == last_cmd and cmd in ('c', 'l', 'L'):
            cmd_str = ""
        else:
            cmd_str = cmd
            last_cmd = cmd
            
        arg_strs = [format_f(a) for a in args]
        seg = cmd_str
        for a in arg_strs:
            if not seg or seg[-1].isalpha():
                seg += a
            elif a.startswith('-'):
                seg += a
            else:
                seg += " " + a
        parts.append(seg)
    return "".join(parts)

def optimize_file(filepath):
    if 'ic_launcher_background.xml' in filepath:
        return
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    orig_size = len(content.encode('utf-8'))
    
    has_group = '<group' in content
    group_open = ""
    group_close = ""
    if has_group:
        gm = re.search(r'(<group[^>]*>)', content)
        if gm:
            group_open = "    " + gm.group(1) + "\n"
            group_close = "    </group>\n"
            
    width_m = re.search(r'(?:android|ns0):width="([^"]+)"', content)
    height_m = re.search(r'(?:android|ns0):height="([^"]+)"', content)
    vw_m = re.search(r'(?:android|ns0):viewportWidth="([^"]+)"', content)
    vh_m = re.search(r'(?:android|ns0):viewportHeight="([^"]+)"', content)
    
    width = width_m.group(1) if width_m else "24dp"
    height = height_m.group(1) if height_m else "24dp"
    vw = vw_m.group(1) if vw_m else "2048"
    vh = vh_m.group(1) if vh_m else "2048"
    
    comment_m = re.search(r'(<!--.*?-->)', content, re.DOTALL)
    comment = ("    " + comment_m.group(1) + "\n") if comment_m else ""
    
    path_matches = list(re.finditer(r'<path\s+([^>]+?)(?:/>|>\s*</path>)', content, re.DOTALL))
    parsed_paths = []
    for m in path_matches:
        tag_text = m.group(1)
        fill_m = re.search(r'(?:android|ns0):fillColor="([^"]+)"', tag_text)
        fill = fill_m.group(1) if fill_m else None
        pd_m = re.search(r'(?:android|ns0):pathData="([^"]+)"', tag_text)
        pd = pd_m.group(1) if pd_m else ""
        tokens = token_pattern.findall(pd)
        subpaths = parse_subpaths(tokens)
        opt_subpaths = []
        for sp in subpaths:
            opt_sp = simplify_and_optimize_subpath(sp, dev_thresh=1.4)
            if opt_sp:
                opt_subpaths.append(format_subpath(opt_sp))
        if opt_subpaths:
            parsed_paths.append((fill, opt_subpaths))
            
    # Merge adjacent paths with same fillColor while total string length <= 25000
    # Strictly enforce character limit well below AAPT2's 32,767 limit
    merged = []
    for fill, sp_list in parsed_paths:
        for sp_str in sp_list:
            if merged and merged[-1][0] == fill:
                curr_len = sum(len(s) for s in merged[-1][1])
                if curr_len + len(sp_str) <= 25000:
                    merged[-1][1].append(sp_str)
                    continue
            merged.append([fill, [sp_str]])
                
    lines = [
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        f'    android:width="{width}"',
        f'    android:height="{height}"',
        f'    android:viewportWidth="{vw}"',
        f'    android:viewportHeight="{vh}">',
    ]
    if comment:
        lines.append(comment.rstrip())
    if has_group:
        lines.append(group_open.rstrip())
        indent = "        "
    else:
        indent = "    "
        
    for fill, sp_list in merged:
        pd_str = "".join(sp_list)
        # Verify len <= 28000
        assert len(pd_str) <= 28000, f"PathData length {len(pd_str)} exceeds limit in {filepath}"
        lines.append(f'{indent}<path android:fillColor="{fill}" android:pathData="{pd_str}" />')
        
    if has_group:
        lines.append(group_close.rstrip())
    lines.append('</vector>\n')
    
    new_content = "\n".join(lines)
    new_size = len(new_content.encode('utf-8'))
    
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(new_content)

def main():
    files = glob.glob('core/ui/src/main/res/drawable/*.xml') + glob.glob('app/src/main/res/drawable/*.xml')
    for f in sorted(files):
        optimize_file(f)

if __name__ == '__main__':
    main()

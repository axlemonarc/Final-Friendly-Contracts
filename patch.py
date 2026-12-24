"""Usage: python3 patch.py original.jar classes_dir fixed.jar"""
import struct, sys, zipfile

class Pool:
    def __init__(s, data):
        s.data = data; s.count = struct.unpack(">H", data[8:10])[0]; s.e = {}
        pos, i = 10, 1
        while i < s.count:
            t = data[pos]
            n = 3 + struct.unpack(">H", data[pos+1:pos+3])[0] if t == 1 else \
                {5:9, 6:9, 7:3, 8:3, 16:3, 19:3, 20:3, 15:4}.get(t, 5)
            s.e[i] = (t, pos, data[pos:pos+n]); pos += n; i += 2 if t in (5,6) else 1
        s.end = pos; s.new = b""; s.next = s.count
    def u2(s, b, o): return struct.unpack(">H", b[o:o+2])[0]
    def utf(s, i): return s.e[i][2][3:].decode("utf-8", "replace")
    def add(s, tag, body):
        s.new += bytes([tag]) + body; s.next += 1; return s.next - 1
    def add_utf(s, text): return s.add(1, struct.pack(">H", len(text)) + text.encode())
    def method(s, cls, name):
        hits = [(i, at, b) for i, (t, at, b) in s.e.items() if t == 10
                and s.utf(s.u2(s.e[s.u2(b,1)][2], 1)) == cls
                and s.utf(s.u2(s.e[s.u2(b,3)][2], 1)) == name]
        assert len(hits) == 1, (cls, name)
        return hits[0]
    def build(s, edited):
        out = bytearray(edited[:s.end] + s.new + edited[s.end:])
        out[8:10] = struct.pack(">H", s.next)
        return bytes(out)

def menu(data):
    p = Pool(data); _, at, _ = p.method("me/gab/fc/Style", "fill")
    cls = p.add(7, struct.pack(">H", p.add_utf("me/gab/fc/Gaps")))
    out = bytearray(data); out[at+1:at+3] = struct.pack(">H", cls)
    return p.build(bytes(out))

def contracts(data):
    p = Pool(data); index, at, b = p.method("me/gab/fc/Contracts", "prompt")
    nat = p.e[p.u2(b,3)][2]
    name = p.u2(nat, 1); desc = p.utf(p.u2(nat, 3))
    cls = p.add(7, struct.pack(">H", p.add_utf("me/gab/fc/Typing")))
    new_desc = p.add_utf("(Lme/gab/fc/Contracts;" + desc[1:])
    new_nat = p.add(12, struct.pack(">HH", name, new_desc))
    out = bytearray(data); out[at+1:at+5] = struct.pack(">HH", cls, new_nat)
    call = b"\xb6" + struct.pack(">H", index)           # invokevirtual
    sites = 0; i = data.find(call, p.end)
    while i >= 0:
        out[i] = 0xb8; sites += 1; i = data.find(call, i + 3)   # invokestatic
    assert sites == 4, sites
    return p.build(bytes(out))

def screens(data):
    """Chest titles: one dark gold, readable on the light background."""
    p = Pool(data); out = bytearray(data); n = 0
    old = {949406, 2052031, 1802026, 8005816, 11674146, 11889152, 32659}
    for t, at, b in p.e.values():
        if t == 3 and struct.unpack(">i", b[1:])[0] in old:
            out[at+1:at+5] = struct.pack(">i", 0x7A4F00); n += 1
    assert n == 6, n
    # PUBLIC's colour is a sipush; ldc_w has the same length and can hold the new value
    call = b"\x11" + struct.pack(">H", 32659)
    assert data.count(call) == 1
    const = p.add(3, struct.pack(">i", 0x7A4F00))
    at = data.index(call)
    out[at:at+3] = b"\x13" + struct.pack(">H", const)
    return p.build(bytes(out))

edits = {"me/gab/fc/Menu.class": menu, "me/gab/fc/Contracts.class": contracts,
         "me/gab/fc/Menu$Screen.class": screens}
src, classes, dst = sys.argv[1:]
with zipfile.ZipFile(src) as a, zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED) as b:
    for item in a.infolist():
        data = a.read(item)
        b.writestr(item, edits.get(item.filename, lambda d: d)(data))
    for n in ("Gaps", "Look", "Typing"):
        import glob, os
        for f in glob.glob(f"{classes}/me/gab/fc/{n}*.class"):
            b.write(f, "me/gab/fc/" + os.path.basename(f))

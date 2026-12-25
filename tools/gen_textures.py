#!/usr/bin/env python3
"""Generate placeholder pixel-art textures for the Christmas Pack.

Outputs (shared-assets/textures/):
  candy_blaster.png          16x16  item icon
  gift_block.png             16x16  block texture
  santa_jetpack.png          16x16  item icon
  santa_jetpack_layer.png    64x32  armor layer sheet (Java equipment + Bedrock attachable)
  sleigh_bell.png            16x16  item icon
  flying_sleigh.png          128x128 sleigh box-UV atlas (Bedrock entity + Java model)
  pack_icon.png              128x128 pack icon (both editions)
"""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "shared-assets" / "textures"
OUT.mkdir(parents=True, exist_ok=True)

# ---- palette -----------------------------------------------------------------
OUTLINE = (58, 31, 36, 255)     # #3A1F24
RED = (196, 30, 58, 255)        # #C41E3A
DARK_RED = (154, 27, 46, 255)   # #9A1B2E
DEEP_RED = (110, 18, 32, 255)   # #6E1220
WHITE = (245, 245, 245, 255)    # #F5F5F5
LIGHT_GRAY = (216, 216, 216, 255)
GOLD = (242, 201, 76, 255)      # #F2C94C
DARK_GOLD = (199, 154, 46, 255) # #C79A2E
GREEN = (27, 122, 61, 255)      # #1B7A3D
STRAP = (64, 44, 32, 255)       # dark brown strap
RUNNER = (52, 52, 60, 255)      # dark iron runner
TRANSPARENT = (0, 0, 0, 0)

PALETTE = {
    "O": OUTLINE, "R": RED, "r": DARK_RED, "d": DEEP_RED,
    "W": WHITE, "w": LIGHT_GRAY, "G": GOLD, "g": DARK_GOLD,
    "E": GREEN, "B": STRAP, "K": RUNNER, ".": TRANSPARENT,
}


# ---- helpers -----------------------------------------------------------------
def from_rows(rows):
    h, w = len(rows), len(rows[0])
    img = Image.new("RGBA", (w, h), TRANSPARENT)
    px = img.load()
    for y, row in enumerate(rows):
        if len(row) != w:
            raise ValueError(f"row {y} length {len(row)} != {w}: {row!r}")
        for x, ch in enumerate(row):
            px[x, y] = PALETTE[ch]
    return img


def add_outline(img, color=OUTLINE):
    """Add a 1px outline around opaque pixels (4-neighbourhood)."""
    w, h = img.size
    src = img.load()
    out = img.copy()
    dst = out.load()
    for y in range(h):
        for x in range(w):
            if src[x, y][3] != 0:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and src[nx, ny][3] != 0:
                    dst[x, y] = color
                    break
    return out


# ---- gift block (16x16, opaque) ------------------------------------------------
GIFT_BLOCK_ROWS = [
    "OOOOOOOOOOOOOOOO",
    "ORRRGGGWWGGGRRRO",
    "ORRGGGGWWGGGGRRO",
    "ORRRGGGWWGGGRRRO",
    "ORRRRRGWWGRRRRRO",
    "ORRRRRRWWRRRRRRO",
    "ORRRRRRWWRRRRRRO",
    "OWWWWWWWWWWWWWWO",
    "OWWWWWWWWWWWWWWO",
    "ORRRRRRWWRRRRrRO",
    "ORRRRRRWWRRRRrRO",
    "ORRRRRRWWRRRRrRO",
    "ORRRRRRWWRRRRrRO",
    "ORRRRRRWWRRRRrRO",
    "ORRRRRRWWRRRRrRO",
    "OOOOOOOOOOOOOOOO",
]


def make_gift_block():
    return from_rows(GIFT_BLOCK_ROWS)


# ---- candy blaster (16x16, transparent background) -----------------------------
def make_candy_blaster():
    img = Image.new("RGBA", (16, 16), TRANSPARENT)
    px = img.load()

    # diagonal candy-striped barrel, bottom-left -> top-right
    for i in range(9):
        x, y = 2 + i, 13 - i
        color = RED if (i // 2) % 2 == 0 else WHITE
        px[x, y] = color
        if x + 1 < 16:
            px[x + 1, y] = color

    # gold muzzle block at the top-right end (4x4 with dark bore)
    for y in range(1, 5):
        for x in range(9, 13):
            px[x, y] = GOLD
    for y in range(2, 4):
        for x in range(10, 12):
            px[x, y] = DEEP_RED

    # grip below the barrel
    for y in range(11, 13):
        for x in range(5, 7):
            px[x, y] = DARK_RED

    return add_outline(img)


# ---- santa jetpack item icon (16x16, transparent background) -------------------
def make_santa_jetpack():
    img = Image.new("RGBA", (16, 16), TRANSPARENT)
    px = img.load()

    def rect(x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                px[x, y] = c

    # backplate / straps between the twin rockets
    rect(6, 4, 9, 11, STRAP)

    for x0 in (2, 10):  # left rocket at cols 2-5, right at 10-13
        rect(x0, 4, x0 + 3, 9, RED)        # red body
        rect(x0, 2, x0 + 3, 3, WHITE)      # white cap
        rect(x0, 7, x0 + 3, 8, GOLD)       # gold band
        rect(x0 + 1, 10, x0 + 1 + 1, 11, DARK_GOLD)  # nozzle
        rect(x0 + 1, 12, x0 + 2, 13, GOLD)           # thrust flame

    return add_outline(img)


# ---- armor layer sheet (64x32) for Java equipment + Bedrock attachable ---------
def make_jetpack_layer():
    img = Image.new("RGBA", (64, 32), TRANSPARENT)
    px = img.load()

    def rect(x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                px[x, y] = c

    # body box (all faces unrolled): x16-39, y16-31
    rect(16, 16, 39, 31, RED)
    rect(16, 16, 39, 17, WHITE)        # collar trim
    rect(16, 30, 39, 31, WHITE)        # hem trim
    rect(27, 18, 28, 29, GOLD)         # center gold stripe
    # arms box: x40-55, y16-31
    rect(40, 16, 55, 31, RED)
    rect(40, 16, 55, 17, WHITE)        # shoulder trim
    rect(40, 29, 55, 31, WHITE)        # cuffs
    return img


# ---- sleigh bell (16x16, transparent background) -------------------------------
def make_sleigh_bell():
    img = Image.new("RGBA", (16, 16), TRANSPARENT)
    px = img.load()

    def rect(x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                if 0 <= x < 16 and 0 <= y < 16:
                    px[x, y] = c

    # red ribbon bow + gold hanger
    rect(6, 1, 9, 2, RED)
    rect(5, 2, 6, 3, DARK_RED)
    rect(9, 2, 10, 3, DARK_RED)
    rect(7, 3, 8, 4, DARK_GOLD)

    # gold bell dome
    for y, half in ((5, 2), (6, 3), (7, 4), (8, 5), (9, 5), (10, 5)):
        rect(7 - half, y, 8 + half, y, GOLD)

    # white highlight on upper-left, dark gold shade on right
    px[5, 6] = WHITE
    px[6, 5] = WHITE
    px[5, 7] = WHITE
    rect(11, 7, 11, 10, DARK_GOLD)
    rect(12, 9, 12, 10, DARK_GOLD)

    # rim + clapper
    rect(2, 11, 13, 12, DARK_GOLD)
    rect(3, 11, 8, 11, GOLD)
    rect(7, 13, 8, 14, DARK_GOLD)

    return add_outline(img)


# ---- flying sleigh texture atlas (128x128) ------------------------------------
# Boxes are (name, origin[x, y, z], size[w, h, d], colour) in model pixels.
# Model space: +x right, +y up, -z forward (front of sleigh). Entity origin is
# the bottom centre. Keep these boxes identical in Bedrock geometry JSON and
# Java FlyingSleighModel.
SLEIGH_TEXTURE_SIZE = 128
SLEIGH_BOX_COLOURS = {
    "red": RED,
    "dark_red": DARK_RED,
    "deep_red": DEEP_RED,
    "gold": GOLD,
    "white": WHITE,
    "runner": RUNNER,
}
SLEIGH_BOX_DEFS = [
    ("body",      [-6, 5, -10], [12, 4, 20], "red"),
    ("front_trim", [-6, 9, -12], [12, 2, 2], "gold"),
    ("backrest",  [-6, 9, 8],   [12, 6, 2],  "dark_red"),
    ("cushion",   [-5, 9, -8],  [10, 1, 16], "white"),
    ("rail",      [-7, 9, -9],  [1, 2, 18],  "gold"),
    ("runner",    [-7, 0, -13], [1, 1, 26],  "runner"),
    ("strut",     [-7, 1, -9],  [1, 4, 1],   "gold"),
]


def pack_sleigh_uvs():
    """Shelf-pack unique boxes and return (uv_by_name, total_size, rects)."""
    size = SLEIGH_TEXTURE_SIZE
    uvs = {}
    rects = []
    x, y, row_h = 2, 2, 0
    for name, _origin, dim, _colour in SLEIGH_BOX_DEFS:
        w, h, d = dim
        # Box UV footprint is (2d + 2w) wide and (d + h) tall.
        fw, fh = 2 * d + 2 * w, d + h
        if x + fw > size - 2:
            x = 2
            y += row_h + 2
            row_h = 0
        uvs[name] = (x, y)
        rects.append((name, x, y, fw, fh))
        x += fw + 2
        row_h = max(row_h, fh)
    if y + row_h > size - 2:
        raise ValueError("sleigh texture atlas overflow")
    return uvs, rects


def make_flying_sleigh_texture():
    uvs, rects = pack_sleigh_uvs()
    colours = {name: SLEIGH_BOX_COLOURS[c] for name, _o, _d, c in SLEIGH_BOX_DEFS}
    img = Image.new("RGBA", (SLEIGH_TEXTURE_SIZE, SLEIGH_TEXTURE_SIZE), TRANSPARENT)
    px = img.load()
    for name, x, y, fw, fh in rects:
        c = colours[name]
        for py in range(y, y + fh):
            for pxx in range(x, x + fw):
                px[pxx, py] = c
    return img, uvs


# ---- pack icon (128x128) -------------------------------------------------------
def make_pack_icon(gift_img):
    return gift_img.resize((128, 128), Image.Resampling.NEAREST)


# ---- main ----------------------------------------------------------------------
def main():
    gift = make_gift_block()
    sleigh_img, sleigh_uvs = make_flying_sleigh_texture()
    for name, (u, v) in sleigh_uvs.items():
        _n, _o, dim, _c = next(b for b in SLEIGH_BOX_DEFS if b[0] == name)
        print(f"sleigh uv {name}: [{u}, {v}] size={dim}")
    outputs = {
        "gift_block.png": gift,
        "candy_blaster.png": make_candy_blaster(),
        "santa_jetpack.png": make_santa_jetpack(),
        "santa_jetpack_layer.png": make_jetpack_layer(),
        "sleigh_bell.png": make_sleigh_bell(),
        "flying_sleigh.png": sleigh_img,
        "pack_icon.png": make_pack_icon(gift),
    }
    for name, img in outputs.items():
        path = OUT / name
        img.save(path)
        print(f"wrote {path.relative_to(ROOT)} ({img.width}x{img.height})")


if __name__ == "__main__":
    main()

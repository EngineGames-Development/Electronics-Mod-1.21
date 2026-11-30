"""Builds all Electronics Mod models in Blender and exports them as Minecraft block models.

Usage (from the project root):
  blender --background --python tools/blender/build_models.py              # build .blend + export + previews
  blender --background --python tools/blender/build_models.py -- --no-render
  blender tools/blender/electronics_models.blend --background --python tools/blender/export_models.py

Every model is a collection "mc:<name>". Every box is a mesh object with custom properties:
  mc_tex   texture variable for all faces
  mc_faces JSON dict of per-face texture overrides, e.g. {"up": "top"}
  mc_hide  JSON list of faces that are not exported
  mc_tint  tint index (-1 = none)
You can edit the boxes in Blender (move / scale them, change the properties) and re-export.
Boxes must stay axis aligned. Blender units: 1 block = 1 m, Minecraft pixel = 1/16 m.
"""
import json
import math
import os
import sys

import bmesh
import bpy

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import model_defs  # noqa: E402

PROJECT = os.path.abspath(os.path.join(HERE, "..", ".."))
ASSETS = os.path.join(PROJECT, "src", "main", "resources", "assets", "electronicsmod")
TEXTURES = os.path.join(ASSETS, "textures")
BLEND_FILE = os.path.join(HERE, "electronics_models.blend")
PREVIEW_DIR = os.path.join(HERE, "previews")

FACES = ["down", "up", "north", "south", "west", "east"]


# ------------------------------------------------------------------ coordinate helpers
def mc_to_bl(x, y, z):
    """Minecraft pixel coords -> Blender metres (z up, north = +Y)."""
    return (x / 16.0, (16.0 - z) / 16.0, y / 16.0)


def bl_to_mc(v):
    return (v[0] * 16.0, v[2] * 16.0, 16.0 - v[1] * 16.0)


def clamp16(v):
    return max(0.0, min(16.0, v))


def face_uv(face, f, t):
    """Minecraft's automatic UV for a face, clamped to the texture."""
    fx, fy, fz = f
    tx, ty, tz = t
    uv = {
        "down": [fx, 16 - tz, tx, 16 - fz],
        "up": [fx, fz, tx, tz],
        "north": [16 - tx, 16 - ty, 16 - fx, 16 - fy],
        "south": [fx, 16 - ty, tx, 16 - fy],
        "west": [fz, 16 - ty, tz, 16 - fy],
        "east": [16 - tz, 16 - ty, 16 - fz, 16 - fy],
    }[face]
    uv = [round(clamp16(v), 3) for v in uv]
    if uv[0] == uv[2]:
        uv[2] = min(16, uv[0] + 1) if uv[0] < 16 else uv[0] - 1
    if uv[1] == uv[3]:
        uv[3] = min(16, uv[1] + 1) if uv[1] < 16 else uv[1] - 1
    return uv


def face_corners(face, f, t):
    """Corners (in MC coords) of a face in order (u0,v0), (u1,v0), (u1,v1), (u0,v1)."""
    fx, fy, fz = f
    tx, ty, tz = t
    return {
        "up": [(fx, ty, fz), (tx, ty, fz), (tx, ty, tz), (fx, ty, tz)],
        "down": [(fx, fy, tz), (tx, fy, tz), (tx, fy, fz), (fx, fy, fz)],
        "north": [(tx, ty, fz), (fx, ty, fz), (fx, fy, fz), (tx, fy, fz)],
        "south": [(fx, ty, tz), (tx, ty, tz), (tx, fy, tz), (fx, fy, tz)],
        "west": [(fx, ty, fz), (fx, ty, tz), (fx, fy, tz), (fx, fy, fz)],
        "east": [(tx, ty, tz), (tx, ty, fz), (tx, fy, fz), (tx, fy, tz)],
    }[face]


# ------------------------------------------------------------------ materials
_materials = {}


def material_for(tex_path):
    """Material with the Minecraft texture (nearest-neighbour filtering)."""
    if tex_path in _materials:
        return _materials[tex_path]
    name = tex_path.split(":")[-1]
    mat = bpy.data.materials.new(name)
    mat.use_nodes = True
    nodes = mat.node_tree.nodes
    bsdf = nodes.get("Principled BSDF")
    img_path = os.path.join(TEXTURES, name + ".png")
    if os.path.exists(img_path):
        img = bpy.data.images.load(img_path, check_existing=True)
        img.filepath = bpy.path.relpath(img_path) if bpy.data.filepath else img_path
        node = nodes.new("ShaderNodeTexImage")
        node.image = img
        node.interpolation = "Closest"
        mat.node_tree.links.new(node.outputs["Color"], bsdf.inputs["Base Color"])
        mat.node_tree.links.new(node.outputs["Alpha"], bsdf.inputs["Alpha"])
        mat.blend_method = "CLIP"
    bsdf.inputs["Roughness"].default_value = 0.6
    _materials[tex_path] = mat
    return mat


# ------------------------------------------------------------------ build
def build_box(name, b, textures, collection):
    f, t = b["from"], b["to"]
    faces_override = b.get("faces", {})
    hide = b.get("hide", [])
    mesh = bpy.data.meshes.new(name)
    bm = bmesh.new()
    uv_layer = bm.loops.layers.uv.new("UVMap")
    slot_names = []
    for face in FACES:
        tex_key = faces_override.get(face, b["tex"])
        tex_path = textures[tex_key]
        if tex_path not in slot_names:
            slot_names.append(tex_path)
        verts = [bm.verts.new(mc_to_bl(*c)) for c in face_corners(face, f, t)]
        bf = bm.faces.new(verts)
        bf.material_index = slot_names.index(tex_path)
        u0, v0, u1, v1 = face_uv(face, f, t)
        for loop, (u, v) in zip(bf.loops, [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]):
            loop[uv_layer].uv = (u / 16.0, 1.0 - v / 16.0)
        if face in hide:
            bf.hide = False  # keep visible in Blender, flagged via property
    bmesh.ops.remove_doubles(bm, verts=bm.verts, dist=1e-6)
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    bm.to_mesh(mesh)
    bm.free()
    for tp in slot_names:
        mesh.materials.append(material_for(tp))
    obj = bpy.data.objects.new(name, mesh)
    obj["mc_tex"] = b["tex"]
    obj["mc_faces"] = json.dumps(faces_override)
    obj["mc_hide"] = json.dumps(hide)
    obj["mc_tint"] = b.get("tint", -1)
    collection.objects.link(obj)
    return obj


def build_all():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    root = bpy.context.scene.collection
    spacing = 1.6
    cols = 6
    for i, (name, m) in enumerate(model_defs.MODELS.items()):
        coll = bpy.data.collections.new("mc:" + name)
        root.children.link(coll)
        coll["mc_textures"] = json.dumps(m["textures"])
        coll["mc_display"] = m["display"] or ""
        coll["mc_particle"] = m["particle"]
        objs = [build_box(f"{name}.{j:02d}", b, m["textures"], coll) for j, b in enumerate(m["boxes"])]
        # lay the models out on a grid so the whole set is visible in Blender
        ox, oy = (i % cols) * spacing, -(i // cols) * spacing
        coll["mc_offset"] = [ox, oy]
        for o in objs:
            o.location = (ox, oy, 0)


# ------------------------------------------------------------------ export
DISPLAY_FLOOR = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 3, 0], "scale": [0.9, 0.9, 0.9]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
    "fixed": {"rotation": [90, 0, 0], "translation": [0, 0, -3], "scale": [0.8, 0.8, 0.8]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 2], "scale": [0.5, 0.5, 0.5]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 4, 0], "scale": [0.6, 0.6, 0.6]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 4, 0], "scale": [0.6, 0.6, 0.6]},
}


def export_collection(coll):
    name = coll.name[3:]
    textures = json.loads(coll["mc_textures"])
    display = coll.get("mc_display", "")
    ox, oy = coll.get("mc_offset", [0, 0])
    elements = []
    for obj in sorted(coll.objects, key=lambda o: o.name):
        if obj.type != "MESH":
            continue
        ws = [obj.matrix_world @ v.co for v in obj.data.vertices]
        ws = [(w[0] - ox, w[1] - oy, w[2]) for w in ws]
        mc = [bl_to_mc(w) for w in ws]
        f = [round(min(p[i] for p in mc), 3) for i in range(3)]
        t = [round(max(p[i] for p in mc), 3) for i in range(3)]
        faces_override = json.loads(obj.get("mc_faces", "{}"))
        hide = json.loads(obj.get("mc_hide", "[]"))
        tint = int(obj.get("mc_tint", -1))
        faces = {}
        for face in FACES:
            if face in hide:
                continue
            entry = {"uv": face_uv(face, f, t), "texture": "#" + faces_override.get(face, obj["mc_tex"])}
            if tint >= 0:
                entry["tintindex"] = tint
            faces[face] = entry
        elements.append({"name": obj.name, "from": f, "to": t, "faces": faces})
    out = {"credit": "Built in Blender with tools/blender/build_models.py", "ambientocclusion": False,
           "textures": dict(textures, particle=coll.get("mc_particle", next(iter(textures.values())))),
           "elements": elements}
    if display == "floor":
        out["parent"] = "minecraft:block/block"
        out["display"] = DISPLAY_FLOOR
    elif display == "block":
        out["parent"] = "minecraft:block/block"
    path = os.path.join(ASSETS, "models", "block", name + ".json")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as fh:
        json.dump(out, fh, indent=2)
    return name


def export_all():
    names = [export_collection(c) for c in bpy.data.collections if c.name.startswith("mc:")]
    print(f"exported {len(names)} models")
    return names


# ------------------------------------------------------------------ previews
def render_previews():
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 24
    scene.cycles.use_denoising = False
    scene.render.resolution_x = 256
    scene.render.resolution_y = 256
    scene.render.film_transparent = True
    world = bpy.data.worlds.new("World")
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs["Strength"].default_value = 0.9
    scene.world = world
    sun = bpy.data.objects.new("Sun", bpy.data.lights.new("Sun", "SUN"))
    sun.data.energy = 3.0
    sun.rotation_euler = (math.radians(50), math.radians(10), math.radians(30))
    scene.collection.objects.link(sun)
    cam_data = bpy.data.cameras.new("Cam")
    cam_data.type = "ORTHO"
    cam = bpy.data.objects.new("Cam", cam_data)
    scene.collection.objects.link(cam)
    scene.camera = cam
    colls = [c for c in bpy.data.collections if c.name.startswith("mc:")]
    for c in colls:
        ox, oy = c.get("mc_offset", [0, 0])
        tall = c.get("mc_display") == "block"
        for other in colls:
            other.hide_render = other is not c
        cx, cy, cz = ox + 0.5, oy + 0.5, 0.5 if tall else 0.15
        d = 3.0
        cam.location = (cx + d * 0.7, cy + d * 0.7, cz + d * 0.62)
        direction = (cx - cam.location[0], cy - cam.location[1], cz - cam.location[2])
        cam.rotation_euler = vec_to_euler(direction)
        cam_data.ortho_scale = 1.9 if tall else 1.6
        scene.render.filepath = os.path.join(PREVIEW_DIR, c.name[3:] + ".png")
        bpy.ops.render.render(write_still=True)
    for other in colls:
        other.hide_render = False


def vec_to_euler(d):
    from mathutils import Vector
    return Vector(d).to_track_quat("-Z", "Y").to_euler()


if __name__ == "__main__":
    args = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
    build_all()
    bpy.ops.wm.save_as_mainfile(filepath=BLEND_FILE)
    # make texture paths relative so the .blend works on every machine
    for img in bpy.data.images:
        img.filepath = bpy.path.relpath(bpy.path.abspath(img.filepath))
    bpy.ops.wm.save_as_mainfile(filepath=BLEND_FILE)
    export_all()
    if "--no-render" not in args:
        render_previews()
    print("done:", BLEND_FILE)

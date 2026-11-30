"""Re-exports all models from the opened .blend file to Minecraft JSON.

  blender tools/blender/electronics_models.blend --background --python tools/blender/export_models.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import build_models  # noqa: E402

build_models.export_all()
if "--render" in sys.argv:
    build_models.render_previews()

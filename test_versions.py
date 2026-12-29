import tempfile, json, subprocess, shutil, sys
from pathlib import Path
versions=json.loads(Path("versions.json").read_text())
assert len(set(versions))==len(versions)==22
for v in versions:
    with tempfile.TemporaryDirectory() as tmp:
        root=Path(tmp)/"mod"
        shutil.copytree("mod",root,ignore=shutil.ignore_patterns("build",".gradle","__pycache__"))
        subprocess.run([sys.executable,"-X","utf8","mod/adaptar.py",v,str(root)],check=True)
        meta=json.loads((root/"src/main/resources/fabric.mod.json").read_text())
        assert meta["depends"]["minecraft"]==v
        for name in ("ClickGui","Ui","Module","Peaceful","Hud","PauseMenu","Friends","Online","FriendsScreen","Guarda","Wardrobe"):
            assert (root/f"src/main/java/peaceful/{name}.java").is_file()
        for name in ("Module","ClickGui","Friends"):
            relative=f"src/main/java/peaceful/{name}.java"
            import re
            pattern=r"^    ([A-Z_0-9]+)\("
            if name=="Module":
                assert re.findall(pattern,(root/relative).read_text("utf8"),re.M)==re.findall(pattern,Path("mod",relative).read_text("utf8"),re.M)
            if name=="Friends": assert (root/relative).read_bytes()==Path("mod",relative).read_bytes()
        java=root/"src/main/java/peaceful"
        assets=root/"src/main/resources/assets"
        version=tuple(map(int,v.split(".")))
        catalog=(assets/"peaceful/guarda_novas.txt").read_text().splitlines()
        assert len(set(catalog))>=63 and "nova_machado_rhitta 3" in catalog
        assert "w.matches(query)" in (java/"Wardrobe.java").read_text("utf8")
        assert "new FriendsScreen(this)" in (java/"MainMenu.java").read_text("utf8")
        assert ("ServerInfo.ServerType.OTHER" in (java/"Servers.java").read_text("utf8"))==(version>=(1,20,2))
        fs=(java/"FriendsScreen.java").read_text("utf8")
        assert ("double horizontal" in fs)==(version>=(1,20,2))
        assert ("antigo_mouseClicked" in fs)==(version>=(1,21,9))
        assert len({row.split()[0] for row in catalog})==len(catalog)
        assert "2.0 / client.getWindow()" in (java/"Wardrobe.java").read_text("utf8")
        assert "2.0 / client.getWindow()" in (java/"ClickGui.java").read_text("utf8")
        assert "reconcile(true)" in (java/"Wardrobe.java").read_text("utf8")
        for row in catalog:
            key,group=row.split()
            stages=[""]+(["_0","_1","_2"] if group in ("5","6") else [])+(["_carregada"] if group=="6" else [])
            for stage in stages:
                model=assets/f"fallen/models/item/w/{key}{stage}.json"
                assert model.is_file(), model
                if version>=(1,21,4):
                    definition=assets/f"fallen/items/w/{model.name}"
                    assert json.loads(definition.read_text())["model"]["model"]=="fallen:item/w/"+model.stem
            assert all((assets/f"fallen/textures/guarda/{key}_{j}.png").exists() for j in range(8))
        for f in (assets/"fallen/models/item/w").glob("nova_*.json"):
            if version>=(1,21,4):
                item=assets/f"fallen/items/w/{f.name}"
                assert json.loads(item.read_text())["model"]["model"]=="fallen:item/w/"+f.stem
        assert (assets/"peaceful/textures/menu/curvas.png").exists()
        keys=re.findall(r"case (\d+) ->",(java/"Curvas.java").read_text("utf8"))
        assert keys and len(keys)==len(set(keys))
        assert "Math.hypot" not in (java/"Ui.java").read_text("utf8")
        assert "DeathVisualMixin" in (root/"src/main/resources/peaceful.mixins.json").read_text("utf8")
        assert 'm.axis("flat"' in (java/"Module.java").read_text("utf8")
        assert 'm.is("badge")' in (java/"Hud.java").read_text("utf8")
        assert 'picked.drag(slideKey' in (java/"ClickGui.java").read_text("utf8")
        echo=(java/"Echo.java").read_text("utf8")
        assert (".next();" in echo)==(version<(1,21))
        assert ("RenderLayers.entityCutoutNoCull" in echo)==(version>=(1,21,11))
        assert ("player.getSkinTexture()" in echo)==(version<(1,20,2))
        assert ("ItemTags.SWORDS" in (java/"Visual.java").read_text("utf8"))==(version>=(1,21,5))
        if len(sys.argv)==3 and sys.argv[1]=="--export-java":
            shutil.copytree(root/"src/main/java",Path(sys.argv[2])/v)
        print(v,len(catalog),"ok",flush=True)

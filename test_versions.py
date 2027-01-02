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
        for cls in ("CombatStats","MatchLog","SprintLabel"):
            assert (java/(cls+".java")).is_file()
        hud=(java/'Hud.java').read_text('utf8')
        assert "CombatStats.kills()" in hud and "CombatStats.deaths()" in hud
        assert "p.isSprinting()&&!p.isSpectator()" in hud and "SprintLabel.value" in hud
        assert "CombatStats.hit(e)" in (java/"Combat.java").read_text("utf8")
        status=(java/'mixin/TotemMixin.java').read_text("utf8")
        assert "CombatStats.status" in status and "packet.content()" in status
        assert "sprintOwner=p" in (java/"Game.java").read_text("utf8")
        gui=(java/'ClickGui.java').read_text("utf8")
        assert "finishRun(true)" in gui and "act_runlabel" in gui
        assert ("nameField.render(ctx.getMatrices(), mx, my, 0f)" in gui)==(version<(1,20))
        assert (assets/"peaceful/textures/gui/combatstats.png").is_file()
        legacy=version<(1,21,4)
        assert (java/'mixin/BladePackMixin.java').is_file()==legacy
        assert ('BladePackMixin' in json.loads((root/'src/main/resources/peaceful.mixins.json').read_text())['client'])==legacy
        assert (java/'BladeResources.java').is_file()==legacy
        assert 'BladeBadge.draw(ctx,mc)' in (java/'Pulse.java').read_text('utf8')
        assert 'verifyBlades' in (root/'build.gradle').read_text('utf8')
        badge=(java/'BladeBadge.java').read_text('utf8')
        assert 'getOffHandStack()' in badge and 'crosshairTarget' in badge and 'other.isInvisible()' in badge
        assert ('SwordItem' in badge)==(version<(1,21,5))
        assert ('getNbt()' in (java/'Guarda.java').read_text('utf8'))==(version<(1,20,5))
        if legacy:
            bridge=(java/'BladeResources.java').read_text('utf8')
            assert ('original.getResourcePackName()' in bridge)==(v=='1.19.2')
            assert ('original.getPack()' in bridge)==(v!='1.19.2')
            assert 'items/' in bridge and 'models/item/diamond_sword.json' in bridge
        pop=(java/'mixin/PopMixin.java').read_text('utf8')
        assert 'PopMixin' in (root/'src/main/resources/peaceful.mixins.json').read_text('utf8')
        assert 'PopTweaks.hidden()' in pop and 'getModelViewStack' not in pop and 'ctx.getMatrices()' not in pop
        if version<(1,21,6):
            assert 'MatrixStack;scale(FFF)V' in pop and 'original * factor' in pop
            assert 'translate(DDD)V' in pop and ('translate(FFF)V' in pop)==(version!=(1,19,2))
        else:
            assert 'InGameOverlayRenderer' in pop and 'matrices.scale(s, s, 1)' in pop
            assert ('OrderedRenderCommandQueue' in pop)==(version>=(1,21,9))
        for cls in ["Atelier","Backdrop","Bench"]: assert (java/(cls+".java")).is_file()
        assert "Atelier.draw(" in (java/"Combat.java").read_text("utf8")
        assert "Visual.swing(" in (java/"mixin/HeldItemMixin.java").read_text("utf8")
        assert (assets/"peaceful/atelier.json").read_bytes()==Path("mod/src/main/resources/assets/peaceful/atelier.json").read_bytes()
        atelier=(java/"Atelier.java").read_text("utf8")
        assert "Models.all.getNow(null)" in atelier and "j<=10;j+=3" in atelier
        assert (".next();" in atelier)==(not v.startswith("1.21")),v
        for i in range(10):
            frames=[(assets/f"peaceful/textures/capes/s{i}_{f}.png").read_bytes() for f in range(8)]
            assert len(set(frames))==8 and all(b[16:24]==bytes.fromhex('0000004000000020') for b in frames)
        assert len(list((assets/"peaceful/textures/capes").glob("s?_?.png")))==80
        for cls,sub in [("Peaceful","Bench.frame()"),("CapeLocal","studio/frame"),("mixin/MenuBgMixin","Backdrop.draw("),("Combat","Pulse.critical("),("World","0x31C1FF")]:
            assert sub in (java/(cls+".java")).read_text("utf8"),(v,cls,sub)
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
        for extra in ['Pulse','Media','CapeLocal','PlayTime','mixin/CapeLocalMixin']:
            assert (java/(extra+'.java')).is_file()
        assert 'Pulse.shader()' in (java/'World.java').read_text('utf8')
        assert 'CapeLocalMixin' in (root/'src/main/resources/peaceful.mixins.json').read_text('utf8')
        assert (assets/'peaceful/media.txt').is_file()
        assert ('getSelectedSlot()' in (java/'Pulse.java').read_text('utf8'))==(version>=(1,21,5))
        if version>=(1,21,6):
            assert (assets/'minecraft/post_effect/peaceful_sat_2700.json').exists()
        echo=(java/"Echo.java").read_text("utf8")
        assert (".next();" in echo)==(version<(1,21))
        assert ("RenderLayers.entityCutoutNoCull" in echo)==(version>=(1,21,11))
        assert ("player.getSkinTexture()" in echo)==(version<(1,20,2))
        assert ("ItemTags.SWORDS" in (java/"Guarda.java").read_text("utf8"))==(version>=(1,21,5))
        hud=(java/"Hud.java").read_text("utf8")
        assert 'ink(0xFFF4F6F5)' in hud and 'labelFor(s)' in hud and 'bind.isPressed()' in hud
        assert 'getEffectType().value()' not in hud or version>=(1,20,5)
        if version<(1,20,2):
            assert '!name.equals("widgets")' in (java/"HudAntigo.java").read_text("utf8")
            assert 'HudAntigo.register()' in (java/"Peaceful.java").read_text("utf8")
        else:
            code=(java/"mixin/InGameHudMixin.java").read_text("utf8")
            for n in ("hotbar","hotbar_selection","hotbar_offhand_left","hotbar_offhand_right"):
                assert f'"peaceful", "hud/{n}"' in code
                assert (assets/f"peaceful/textures/gui/sprites/hud/{n}.png").read_bytes()==(assets/f"minecraft/textures/gui/sprites/hud/{n}.png").read_bytes()
        assert (java/"mixin/PauseTitleMixin.java").exists()==(v in ("1.19.2","1.19.3"))
        if len(sys.argv)==3 and sys.argv[1]=="--export-java":
            shutil.copytree(root/"src/main/java",Path(sys.argv[2])/v)
        print(v,len(catalog),"ok",flush=True)

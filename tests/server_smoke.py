"""Run an installed dedicated server, check readiness and command registration."""
import json, os, pathlib, queue, subprocess, sys, threading, time

root = pathlib.Path(sys.argv[1]).resolve()
command = sys.argv[2:]
(root / "eula.txt").write_text("eula=true\n")
(root / "server.properties").write_text(
    "server-ip=127.0.0.1\nserver-port=25565\nlevel-name=smoke-world\n"
    "view-distance=3\nsimulation-distance=3\nspawn-protection=0\n"
    "enable-rcon=false\nenable-query=false\nmax-players=2\n"
)
lines = queue.Queue()
with (root / "smoke-console.log").open("w", encoding="utf-8") as log:
    p = subprocess.Popen(command, cwd=root, stdin=subprocess.PIPE,
                         stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                         text=True, bufsize=1)
    def pump():
        for line in p.stdout:
            log.write(line)
            log.flush()
            print(line, end="", flush=True)
            lines.put(line)
    t = threading.Thread(target=pump, daemon=True)
    t.start()
    def expect(predicate, seconds):
        deadline = time.monotonic() + seconds
        while time.monotonic() < deadline:
            try:
                line = lines.get(timeout=1)
            except queue.Empty:
                if p.poll() is not None:
                    raise RuntimeError("Server exited before expected output")
                continue
            if predicate(line):
                return line
        raise RuntimeError("Timed out waiting for expected server output")
    def send(command):
        p.stdin.write(command + "\n")
        p.stdin.flush()
    try:
        expect(lambda l: "Done (" in l and 'For help' in l, 600)
        if os.environ.get("WT_EXPECT_FTB") == "1":
            log.flush()
            if "WT Quest Shop: registered native FTB currency reward" not in (root / "smoke-console.log").read_text(encoding="utf-8"):
                raise RuntimeError("Native FTB reward registration was not logged")
            if "WT Quest Shop: registered native FTB currency tasks and quest locks" not in (root / "smoke-console.log").read_text(encoding="utf-8"):
                raise RuntimeError("Native task registration was not logged")
        send("help wtshop")
        expect(lambda l: "/wtshop" in l and "Unknown" not in l and "Incorrect" not in l, 30)
        send("wtshop admin export")
        expect(lambda l: "Exported config/wtquestshop/template.json" in l, 30)
        send("wtshop admin validate_template")
        expect(lambda l: "Valid template: 3 offers, 1 currencies" in l, 30)
        template = json.loads((root / "config/wtquestshop/template.json").read_text())
        assert template["schema"] == 1
        assert len(template["offers"]) == 3
        assert [c["id"] for c in template["currencies"]] == ["coins"]
        send("wtshop admin recovery_status")
        expect(lambda l: "No pending trade" in l, 30)
        marker = root / "smoke-world/wtquestshop/pending-trade.json"
        marker.write_text('{"test":true}')
        send("wtshop admin recovery_status")
        expect(lambda l: "Economy paused:" in l, 30)
        marker.unlink()
        send("wtshop admin recovery_status")
        expect(lambda l: "No pending trade" in l, 30)
        currency = {"id":"tokens","name":"Quest Tokens","icon":"minecraft:emerald","color":"#55FF55","startingBalance":20}
        send("wtshop admin currency " + json.dumps(currency,separators=(",",":")))
        expect(lambda l: "Currency saved" in l, 30)
        offer = {"id":"quest_test","item":"minecraft:diamond","count":1,"currency":"tokens","buy":10,"sell":0,"category":"Quest","unlock":"quest:ABC123","limitMode":"unlimited","limitCount":1}
        send("wtshop admin offer " + json.dumps(offer,separators=(",",":")))
        expect(lambda l: "Offer saved" in l, 30)
        send("wtshop admin export")
        expect(lambda l: "Exported config/wtquestshop/template.json" in l, 30)
        updated = json.loads((root / "config/wtquestshop/template.json").read_text())
        assert currency in updated["currencies"]
        assert offer in updated["offers"]
        # Round-trip the new admin settings using the packaged mod, on both loaders.
        def setting(kind, data):
            send("wtshop admin settings " + kind + " " + json.dumps(data,separators=(",",":")))
            expect(lambda l: "Shop settings saved" in l, 30)
        setting("theme",{"title":"Test Market","icon":"minecraft:emerald"})
        setting("category",{"id":"Quest","name":"Quest Rewards","icon":"minecraft:diamond","color":"#55FF55"})
        setting("scope",{"id":"quest_test","value":"team"})
        setting("cooldown",{"id":"quest_test","value":60})
        setting("cost",{"id":"quest_test","currency":"coins","amount":5})
        setting("reward",{"id":"quest_test","value":"give @s minecraft:diamond 1"})
        setting("rate",{"id":"coins_tokens","from":"coins","to":"tokens","debit":10,"credit":1})
        send("wtshop admin settings reward " + json.dumps({"id":"quest_test","value":"op @s"}))
        expect(lambda l: "Reward must be give" in l, 30)
        send("wtshop admin settings rate " + json.dumps({"id":"bad_reverse","from":"tokens","to":"coins","debit":1,"credit":11}))
        expect(lambda l: "profitable cycle" in l, 30)
        send("wtshop admin export")
        expect(lambda l: "Exported config/wtquestshop/template.json" in l, 30)
        updated = json.loads((root / "config/wtquestshop/template.json").read_text())
        settings = updated["settings"]
        assert settings["title"] == "Test Market" and settings["icon"] == "minecraft:emerald"
        assert settings["categories"]["Quest"]["name"] == "Quest Rewards"
        assert settings["categories"]["Quest"]["color"] == "#55FF55"
        assert settings["rules"]["quest_test"] == {"scope":"team","cooldown":60,"extraCosts":{"coins":5},"reward":"give @s minecraft:diamond 1"}
        assert settings["rates"]["coins_tokens"]["credit"] == 1 and "bad_reverse" not in settings["rates"]
        assert offer in updated["offers"] and currency in updated["currencies"]
        send("wtshop admin validate_template")
        expect(lambda l: "Valid template: 4 offers, 2 currencies" in l, 30)
        send("list")
        expect(lambda l: "players online" in l or ("There are" in l and "players" in l), 30)
        send("stop")
        if p.wait(timeout=120) != 0:
            raise RuntimeError("Server exited with nonzero status")
        t.join(timeout=5)
        print("PASS: dedicated server startup, WT Quest Shop command registration, template export and validation, player list, clean shutdown.")
    finally:
        if p.poll() is None:
            try:
                send("stop")
                p.wait(timeout=30)
            except Exception:
                p.kill()
                p.wait()

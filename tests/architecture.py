from pathlib import Path
from tempfile import TemporaryDirectory
import subprocess

root = Path(__file__).resolve().parents[1]
with TemporaryDirectory() as tmp:
    subprocess.run(["javac", "-d", tmp, str(root/"scripts/ArchitectureCheck.java")], check=True)
    command = ["java", "-cp", tmp, "ArchitectureCheck"]
    subprocess.run(command + [str(root/"examples")], check=True)
    probe = Path(tmp)/"BadController.java"
    probe.write_text("""
class BadController {
    @Autowired OrderRepository repo;
    void load() { for (int id : ids) repo.findById(id); }
}
""", encoding="utf-8")
    result = subprocess.run(command + [tmp], capture_output=True)
    rules = [line.split()[-1] for line in result.stderr.splitlines()]
    if result.returncode != 1 or sorted(rules) != [
        b"CONTROLLER_REPOSITORY", b"FIELD_INJECTION", b"REPOSITORY_IN_LOOP"
    ]:
        raise RuntimeError(result.stderr)
    probe.write_text("class GoodController { /* @Autowired OrderRepository repo; */ }")
    subprocess.run(command + [tmp], check=True)
    print("Three violations detected; comments ignored")

from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
main = (root/'SKILL.md').read_text(encoding='utf8')
if not main.startswith('---\nname: enterprise-java-jpa-standard\ndescription: ') or re.search('[一-龥]',main):
    raise ValueError('Check English front matter and rules')
for folder in ['references','examples','scripts','tests']:
    if not any((root/folder).iterdir()):
        raise ValueError(folder)
for file in root.rglob('*.md'):
    text = file.read_text(encoding='utf8')
    if text.count('```') % 2:
        raise ValueError(file)
    for link in re.findall(r'\]\(([^)]+)\)',text):
        target=(file.parent/link).resolve()
        if not target.is_relative_to(root) or not target.is_file():
            raise ValueError(link)
print('Structure and local links OK')

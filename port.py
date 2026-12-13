from pathlib import Path
import re

def prepare():
    with open('build/mcp-srg.srg', 'w', encoding='utf-8') as mappings:
        for line in Path('build/createMcpToSrg/output.tsrg').read_text().splitlines()[1:]:
            if not line.startswith('\t'):
                owner = line.split()[0]
                mappings.write(f'CL: {owner} {owner}\n')
            elif not line.startswith('\t\t'):
                parts = line.split()
                if len(parts) == 2:
                    mappings.write(f'FD: {owner}/{parts[0]} {owner}/{parts[1]}\n')
                elif len(parts) == 3:
                    mappings.write(f'MD: {owner}/{parts[0]} {parts[1]} {owner}/{parts[2]} {parts[1]}\n')
    import zipfile
    with zipfile.ZipFile(next(Path('libs').glob('beyonddimensions-*.jar'))) as archive:
        with zipfile.ZipFile('build/bd-signatures.jar','w') as signatures:
            path = 'com/wintercogs/beyonddimensions/api/storage/key/IStackRender.class'
            data = archive.read(path)
            import struct
            def signature(match):
                changed = match[1].replace(b'net/minecraft/client/gui/GuiGraphics', b'com/mojang/blaze3d/vertex/PoseStack')
                return b'\x01'+struct.pack('>H',len(changed))+changed
            data = re.sub(rb'\x01..(\(Lnet/minecraft/client/gui/GuiGraphics;[^\x00-\x1f]+?\)V)',signature,data)
            signatures.writestr(path,data)

prepare()

from pathlib import Path
from hashlib import sha256
import json
import subprocess
import sys
from urllib.request import urlopen
from zipfile import ZipFile

root = Path(__file__).resolve().parent
upstream = Path(sys.argv[1]).resolve()
base = '28a67e8ca59c18858a6dc4fdd0975f9519cf180f'
old = 'f6a7f0ab2c3e596665ffc059f17a4b963534008e'

def ensure(destination, source, expected=None):
    path = root/destination
    data = path.read_bytes() if path.exists() else source()
    if expected and sha256(data).hexdigest() != expected.lower():
        raise ValueError('Wrong SHA-256 for '+str(path))
    if not path.exists():
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_bytes(data)

def git(*args):
    return subprocess.check_output(['git','-C',str(upstream),*args])

for name in git('ls-tree','-r','--name-only','-z',base,'libs').decode().split('\0'):
    if name.endswith('.jar'):
        ensure(name,lambda:git('show',base+':'+name))

addon='libs/embersrekindledAddon-aetherworks-1.20.1-1.1.2.jar'
ensure('port-libs/'+addon,lambda:git('show',old+':'+addon),'72544A8F4AB8FB1F9AD8597187CFF90B6F76ABABD26A2603F2757C7F510AC016')
ensure('port-libs/emi-1.1.24+1.19.2+forge.jar',lambda:urlopen('https://cdn.modrinth.com/data/fRiHVvU7/versions/lvh62wOB/emi-1.1.24%2B1.19.2%2Bforge.jar',timeout=60).read(),'1F3902EAE8D9E6A4C719A7C176D9F9DEEE12EC0487CF8A05A61C2D3ECF32D43D')
maven='https://repo.maven.apache.org/maven2/'
extras='port-libs/META-INF/jarjar/mixinextras-forge-0.4.1.jar'
ensure(extras,lambda:urlopen(maven+'io/github/llamalad7/mixinextras-forge/0.4.1/mixinextras-forge-0.4.1.jar',timeout=60).read(),'9D48CB0A40299D283248FDAD8B02C6D175C45B27F9BEC48EF63D7EE8A4EE3066')
with ZipFile(root/extras) as archive:
    nested='META-INF/jars/MixinExtras-0.4.1.jar'
    ensure('port-libs/'+nested,lambda:archive.read(nested),'D13C480D4E84128E76E8F509346F8137CEAA195091B3CFEAF4EBBA584CA68374')
entry=dict(identifier=dict(group='io.github.llamalad7',artifact='mixinextras-forge'),version=dict(range='[0.4.1,)',artifactVersion='0.4.1'),path=extras.removeprefix('port-libs/'),isObfuscated=False)
ensure('port-libs/META-INF/jarjar/metadata.json',lambda:json.dumps({'jars':[entry]}).encode())
if '--tests' in sys.argv:
    for coordinate,checksum in {
        'org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2':'A1DE557821293CE903C213C694165FFF532CF92081BAC4238B9E05B35F04F43F',
        'org/mockito/mockito-core/5.11.0/mockito-core-5.11.0':'F076C96B1F49B8D9BC42E46B0969AAF5684C40C8B5B679D400E5D880073A0E00',
        'org/objenesis/objenesis/3.3/objenesis-3.3':'02DFD0B0439A5591E35B708ED2F5474EB0948F53ABF74637E959B8E4EF69BFEB',
        'net/bytebuddy/byte-buddy/1.14.12/byte-buddy-1.14.12':'970636134D61C183B19F8F58FA631E30D2F2ABCA344B37848A393CAC7863DD70',
        'net/bytebuddy/byte-buddy-agent/1.14.12/byte-buddy-agent-1.14.12':'2B309A9300092E0B696F7C471FD51D9969001DF784C8AB9F07997437D757AD6D'
    }.items():
        ensure('port-libs/test/'+coordinate.split('/')[-1]+'.jar',lambda:urlopen(maven+coordinate+'.jar',timeout=60).read(),checksum)
print('Dependencies ready')

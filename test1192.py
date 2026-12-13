from pathlib import Path

import subprocess
import os
import sys

target = Path('build/porttests')
source = Path('tests1192')
classes = Path('build/unit')
java = Path(os.environ['JAVA_HOME'])/'bin'
classpath = 'build/classes/java/main;build/resources/main;build/unit;build/bd-signatures.jar;'
classpath += ';'.join(path.as_posix() for path in Path('port-libs/test').glob('*.jar'))+';'
classpath += Path('build/port.cp').read_text(encoding='utf-8').replace('\\','/')
files=[]
for path in source.rglob('*.java'):
    files.append(path.as_posix())
print(len(files),'sources')
args=Path('build/unit.args')
args.write_text('-cp "'+classpath+'"\n'+'\n'.join(files), encoding='utf-8')
with open('build/unit-compile.log','wb') as out:
    result=subprocess.run([java/'javac','-J-Duser.language=en','-J-Dfile.encoding=UTF-8','-encoding','UTF-8','-proc:none','-Xmaxerrs','2000','-d',classes,'@build/unit.args'],stderr=out)
if result.returncode: sys.exit(result.returncode)
args.write_text('-cp "'+classpath+'"\n',encoding='utf-8')
with open('build/unit.log','wb') as out:
    result=subprocess.run([java/'java','-Xmx1600m','-Dfile.encoding=UTF-8','@build/unit.args','org.junit.platform.console.ConsoleLauncher','execute','--scan-classpath=build/unit','--disable-ansi-colors','--details=summary'],stdout=out,stderr=subprocess.STDOUT)
sys.exit(result.returncode)

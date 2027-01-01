"""Build with JDK 25. Pass a temporary workspace outside the pack."""
from pathlib import Path
import subprocess, sys, zipfile
here = Path(__file__).resolve().parent
work = Path(sys.argv[1]).resolve()
work.mkdir(exist_ok=True, parents=True)
subprocess.run(['javac','--release','17','-g:none','-d',work,here/'Popup.java'],check=True)
jar = here.parents[1]/'launcher/euphoria-popup.jar'
name = 'lanminecraft/pack/euphoria/Popup'
with zipfile.ZipFile(jar,'w') as z:
    z.writestr(zipfile.ZipInfo('META-INF/MANIFEST.MF'),('Manifest-Version: 1.0\r\nPremain-Class: '+name.replace('/','.')+'\r\n\r\n').encode())
    z.writestr(zipfile.ZipInfo(name+'.class'),(work/(name+'.class')).read_bytes())
file = work/'config/euphoria_patcher/settings.toml'
file.parent.mkdir(parents=True,exist_ok=True)
for nl in ['\r\n','\n']:
    data=nl.join(['[display]','\tdoPopUpLogging = true # ok','doDisplayShaderInGameMessage = true','[other]','doPopUpLogging=true','']).encode()
    file.write_bytes(data)
    for _ in range(2):
        subprocess.run(['java','-javaagent:'+str(jar),'-version'],cwd=work,check=True)
        assert file.read_bytes()==data.replace(b'true',b'false',1)

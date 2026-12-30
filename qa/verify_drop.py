"""Verify the two Item Physics transforms against the original Minecraft renderer."""
import json,subprocess,sys
from pathlib import Path

def verify(root,version):
    cache=root/'caches/fabric-loom'/version
    names={}
    for line in next(cache.glob('*/mappings.tiny')).open(encoding='utf8'):
        if line.startswith('c\t'):
            _,obf,inter,named=line.strip().split('\t')
            names[named.split('/')[-1]]=obf
    cls=names['ItemEntityRenderer']
    matrix=names['MatrixStack']
    code=subprocess.check_output(['javap','-c','-p','-classpath',str(cache/'minecraft-client.jar'),cls],encoding='utf8')
    modern=tuple(map(int,version.split('.')))
    item=names['ItemEntityRenderState' if modern>=(1,21,2) else 'ItemEntity']
    section=next(s for s in code.split('\n\n') if 'void ' in s.partition('\n')[0] and '('+item+', ' in s.partition('\n')[0] and matrix+', ' in s.partition('\n')[0])
    desc='DDD' if version=='1.19.2' else 'FFF'
    rot=names['Quaternion'] if version=='1.19.2' else 'org/joml/Quaternionf'+('c' if modern>=(1,21,5) else '')
    methods=[l for l in section.splitlines() if 'Method '+matrix+'.' in l]
    assert any(':('+desc+')V' in l for l in methods),(version,methods)
    assert any(':(L'+rot+';)V' in l for l in methods),(version,methods)
    print(version,'OK',flush=True)
if __name__=='__main__':
    for v in json.loads((Path(__file__).resolve().parents[1]/'versions.json').read_text()):
        verify(Path(sys.argv[1]),v)

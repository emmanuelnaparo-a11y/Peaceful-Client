"""Compare hand renderer targets with the cached Yarn mapping for each build."""
import json,re,sys
from pathlib import Path
for version in json.loads((Path(__file__).resolve().parents[1]/'versions.json').read_text()):
    v=tuple(map(int,version.split('.')))
    classes={};methods=[]
    file=next((Path(sys.argv[1])/'caches/fabric-loom'/version).glob('*/mappings.tiny'))
    owner=''
    for row in file.open(encoding='utf8'):
        if row.startswith('c\t'):
            _,obf,inter,named=row.strip().split('\t')
            classes[obf]=named.split('/')[-1];owner=classes[obf]
        elif row.startswith('\tm\t') and owner in ('PlayerEntityRenderer','HeldItemRenderer'):
            _,desc,_,_,name=row.split()
            methods.append((owner,name,desc))
    def match(owner,name,args):
        for cls,method,desc in methods:
            if (cls,method)!=(owner,name):continue
            actual=re.sub('L(.*?);',lambda m:classes[m[1]]+';',desc)
            if actual=='('+args+')V':return
        raise AssertionError((version,owner,name,args))
    buffers='OrderedRenderCommandQueue;' if v>=(1,21,9) else 'VertexConsumerProvider;'
    mode='ItemDisplayContext;' if v>=(1,21,5) else ('ModelTransformation$Mode;Z' if v<(1,19,4) else 'ModelTransformationMode;Z')
    match('PlayerEntityRenderer','renderArm','MatrixStack;'+buffers+'I'+('Identifier;ModelPart;Z' if v>=(1,21,2) else 'AbstractClientPlayerEntity;ModelPart;ModelPart;'))
    match('HeldItemRenderer','renderItem','LivingEntity;ItemStack;'+mode+'MatrixStack;'+buffers+'I')
    print(version,'hand + grip OK')

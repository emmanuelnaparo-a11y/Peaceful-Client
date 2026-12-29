"""Letras sem pixel comido: avanços e linha de base em pixels inteiros na escala de GUI 2 (16 px)."""
import pathlib, sys
from fontTools.ttLib import TTFont
D = pathlib.Path(__file__).parent / 'src/main/resources/assets/peaceful/font'
U, PX = 76, 16                      # unidades por pixel, altura em pixels (size 8 x oversample 2)
for nome in ('medium', 'semi'):
    f = TTFont(D / f'{nome}.ttf')
    # em = subida - descida: as versões com STB e com FreeType passam a desenhar no mesmo tamanho
    f['head'].unitsPerEm = U * PX
    f['hhea'].ascent, f['hhea'].descent, f['hhea'].lineGap = 13 * U, -3 * U, 0
    m = f['hmtx'].metrics
    for g, (avanco, lsb) in m.items():
        m[g] = (max(U, round(avanco / U) * U) if avanco else 0, lsb)
    if 'kern' in f: del f['kern']
    f.save(D / f'{nome}.ttf')
    (D / f'{nome}.json').write_text('{"providers":[{"type":"ttf","file":"peaceful:%s.ttf","size":8,"oversample":2}]}\n' % nome)

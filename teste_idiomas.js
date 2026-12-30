const fs=require('fs'),assert=require('node:assert/strict'),vm=require('vm')
const html=fs.readFileSync('src/index.html','utf8')
new vm.Script(html.split('<script>')[1].split('</script>')[0])
const cases={'Sim':'Yes','Não':'No','Abrir':'Open','Restaurar':'Restore','Nova instância':'New instance','Idioma · Language':'Language','Verificando arquivos… 45%':'Checking files… 45%','Excluir':'Delete','Bom dia, Manel':'Good morning, Manel'}
let click
const nodes=Object.keys(cases).map(nodeValue=>({nodeType:3,nodeValue}))
const body={nodeType:1,getAttribute:()=>null,childNodes:nodes}
vm.runInNewContext(fs.readFileSync('src/i18n.js','utf8'),{window:{},document:{body,addEventListener:(k,f)=>click=f},MutationObserver:class{observe(){}},localStorage:{getItem(){},setItem(){}}})
assert.deepEqual(nodes.map(n=>n.nodeValue),Object.values(cases))
click({target:{closest:()=>true,textContent:'Português'}})
assert.deepEqual(nodes.map(n=>n.nodeValue),Object.keys(cases))
click({target:{closest:()=>true,textContent:'English'}})
assert.deepEqual(nodes.map(n=>n.nodeValue),Object.values(cases))
console.log('OK en-pt-en')


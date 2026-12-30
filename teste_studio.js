const assert=require('node:assert/strict'),fs=require('node:fs'),os=require('node:os'),path=require('node:path')
const studio=require('./studio')
const temp=fs.mkdtempSync(path.join(os.tmpdir(),'peaceful-qa-'))
try{
 for(const name of ['config','screenshots','clips','crash-reports'])fs.mkdirSync(path.join(temp,name))
 fs.writeFileSync(path.join(temp,'config','peaceful-stats.tsv'),[
 '2026-12-01\t60000\t4\t2\t4\t180\t950',
 '2026-12-01\t30000\t1\t0\t1\t90\t1050',
 '2026-12-02\t0\t0\t1\t0\t0\t750',
 '2026-11-29\t10000\t7\t0\t7\t111\t1400',
 '2026-12-01\t-2354\tbad'
 ].join('\n'))
 fs.writeFileSync(path.join(temp,'crash-reports/crash-2026-12-01-1.txt'),'')
 const r=studio.stats(temp,'2026-12')
 assert.equal(r.ms,90000);assert.equal(r.kills,5);assert.equal(r.deaths,3);assert.equal(r.best,4);assert.equal(r.fps,150);assert.equal(r.ram,1050);assert.equal(r.days,2);assert.equal(r.crashes,1)
 for(const file of ['screenshots/foto 1.png','screenshots/abc.js','clips/test.MP4','clips/test.exe','clips/capture.webm'])fs.writeFileSync(path.join(temp,file),'')
 const media=studio.media(temp);assert.equal(media.length,3);assert.equal(media.filter(m=>m.video).length,2);assert(media.every(m=>m.url.startsWith('file:')))
 console.log('OK: Wrapped, performance and local media')
}finally{fs.rmSync(temp,{recursive:true,force:true})}

"""Exercise the shipped Windows media protocol with an in-memory Spotify session."""
from pathlib import Path
import subprocess as sp, base64
src=(Path(__file__).resolve().parents[1]/"mod/src/main/resources/assets/peaceful/media.txt").read_text("utf8")
mock="""
function Wait-PeaceResult($op,$kind){return $op}
function Set-PeaceSpotifyVolume([int]$direction){return (50+5*$direction)}
$badCover=[pscustomobject]@{}
$badCover|Add-Member ScriptMethod OpenReadAsync {return [pscustomobject]@{Size=42}}
$sess=[pscustomobject]@{SourceAppUserModelId='Spotify';state='Paused';ix=1}
$sess|Add-Member ScriptMethod TrySkipPreviousAsync {$this.ix--;return $true}
$sess|Add-Member ScriptMethod TrySkipNextAsync {$this.ix++;return $true}
$sess|Add-Member ScriptMethod TryTogglePlayPauseAsync {if($this.state -eq 'Playing'){$this.state='Paused'}else{$this.state='Playing'};return $true}
$sess|Add-Member ScriptMethod GetPlaybackInfo {return @{PlaybackStatus=$this.state}}
$sess|Add-Member ScriptMethod TryGetMediaPropertiesAsync {return @{Title=('Demo '+$this.ix);Artist='Teste';Thumbnail=$badCover}}
$sess|Add-Member ScriptMethod GetTimelineProperties {return @{Position=[TimeSpan]::FromSeconds(51);EndTime=[TimeSpan]::FromSeconds(120);LastUpdatedTime=[DateTimeOffset]::Now}}
$mgr=[pscustomobject]@{}
$mgr|Add-Member ScriptMethod GetSessions {return @($sess)}
"""
script=src[:src.index("$mgr=")]+mock+src[src.index("$last="):]
p=sp.run(["powershell.exe","-NoProfile","-NonInteractive","-Command",script],input="0\n1\n2\n3\n2\n4\n5\n",text=True,stdout=sp.PIPE,check=True,timeout=25)
rows=[r.split(":") for r in p.stdout.splitlines()]
assert rows[5:]==[['volume','45'],['volume','55']],rows
rows=rows[:5]
assert len(rows)==5,rows
for r,(idx,playing) in zip(rows,[(1,0),(0,0),(0,1),(1,1),(1,0)]):
 assert base64.b64decode(r[0]).decode()==f"Demo {idx}",r
 assert base64.b64decode(r[1]).decode()=="Teste"
 assert r[3:]==[str(playing),"51","120"],r
print("Spotify mock - previous / play / next / pause / timeline / volume OK")

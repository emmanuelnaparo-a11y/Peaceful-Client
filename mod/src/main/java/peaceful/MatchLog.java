package peaceful;

import java.util.*;
import java.util.regex.*;

/** Eventos do servidor têm prioridade sobre a estimativa de último golpe. */
final class MatchLog {
    static final long WINDOW=8000;
    private static final String N="([a-zA-Z0-9_]{1,16})";
    private static final String HEAD="^(?:\\[[^\\]\\r\\n]{1,30}\\]\\s*|[⚔✖☠»►|•➜ ]++){0,5}+";
    private static final String END="(?=$|[\\s!.,:;()])";
    private static final Pattern ACTIVE=Pattern.compile(HEAD+N+"\\s+(?:killed|slew|matou|abateu|eliminou|assassinou|mató a|eliminó a)\\s+"+N+END,66);
    private static final Pattern PASSIVE=Pattern.compile(HEAD+N+"\\s+(?:was (?:slain|killed|shot|blown up) by|foi (?:mort[oa]|abatid[oa]|assassinad[oa]|eliminad[oa]|atingid[oa]|explodid[oa]) por|morreu para|fue (?:asesinado|eliminado) por)\\s+"+N+END,66);
    private static final Pattern PERSONAL=Pattern.compile(HEAD+"(?:voc[eê] (?:matou|eliminou|abateu)|you (?:killed|eliminated)|has matado a)\\s+"+N+END,66);
    private static final Pattern FORMAT=Pattern.compile("§[0-9a-fk-orx]",2);
    private final Map<String,Long> hits=new HashMap<>(),pending=new HashMap<>(),recent=new HashMap<>();
    int kills,deaths;
    boolean dead;
    private static String key(String s){return s.toLowerCase(Locale.ROOT);}
    void clearTargets(){hits.clear();pending.clear();recent.clear();}
    void clear(){clearTargets();kills=deaths=0;}
    void alive(boolean alive){
        if(!alive&&!dead)deaths++;
        dead=!alive;
    }
    void hit(String name,long now){
        String id=key(name);
        if(hits.size()<64||hits.containsKey(id))hits.put(id,now);
    }
    void death(String name,long now){
        String id=key(name);
        Long at=hits.remove(id);
        if(at!=null&&now-at<=WINDOW&&!recent.containsKey(id))pending.putIfAbsent(id,now);
    }
    void revive(String name){String id=key(name);pending.remove(id);hits.remove(id);}
    void tick(long now,boolean estimate){
        if(!hits.isEmpty())hits.values().removeIf(t->now-t>WINDOW);
        if(!recent.isEmpty())recent.values().removeIf(t->now-t>=2500);
        if(pending.isEmpty())return;
        var it=pending.entrySet().iterator();
        while(it.hasNext()){
            var e=it.next();
            if(now-e.getValue()<750)continue;
            if(estimate&&recent.putIfAbsent(e.getKey(),now)==null)kills++;
            it.remove();
        }
    }
    void message(String me,String text,long now){
        if(text==null||text.length()>360||text.length()<5)return;
        String line=FORMAT.matcher(text).replaceAll("").strip();
        String killer,who;
        Matcher m=PERSONAL.matcher(line);
        if(m.find()){killer=me;who=m.group(1);}
        else if((m=PASSIVE.matcher(line)).find()){killer=m.group(2);who=m.group(1);}
        else if((m=ACTIVE.matcher(line)).find()){killer=m.group(1);who=m.group(2);}
        else return;
        if(who.equalsIgnoreCase(me)||who.equalsIgnoreCase(killer))return;
        String id=key(who);
        boolean wasTracked=pending.containsKey(id)||hits.containsKey(id);
        pending.remove(id);hits.remove(id);
        if(!killer.equalsIgnoreCase(me)&&!recent.containsKey(id)&&!wasTracked)return;
        if(recent.size()>=256&&!recent.containsKey(id))return;
        if(recent.putIfAbsent(id,now)==null&&killer.equalsIgnoreCase(me))kills++;
    }
}

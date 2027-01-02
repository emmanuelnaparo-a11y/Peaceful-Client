package peaceful;

final class SprintLabel {
    static final String DEFAULT="Auto Sprint Toggled";
    static String value=DEFAULT;
    static String clean(String text){
        String s=text.replaceAll("[\\p{Cc}\\p{Cf}§]","").strip();
        if(s.isEmpty())return DEFAULT;
        return s.substring(0,s.offsetByCodePoints(0,Math.min(32,s.codePointCount(0,s.length()))));
    }
    static String line(String text){return "@sprint "+clean(text);}
    static void restore(java.util.List<String> lines){
        value=DEFAULT;
        for(String s:lines)if(s.startsWith("@sprint ")){value=clean(s.substring(8));return;}
        // Perfis anteriores usavam 0 para o indicador desligado e 1 para ligado.
        Module.SPRINT.values.put("ind",0);
    }
}

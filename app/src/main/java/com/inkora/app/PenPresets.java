package com.inkora.app;

import android.content.SharedPreferences;
import org.json.*;
import java.util.*;

/** Device-local presets that can be applied to either toolbar slot. */
final class PenPresets {
    static final class Preset {
        String name;
        final int brush;
        final PenProfile profile;
        private final boolean hasSmartHold;

        Preset(String name, PenProfile pen) {
            this.name=name;
            brush=pen.brush;
            profile=pen;
            hasSmartHold=true;
        }

        Preset(JSONObject j) throws JSONException {
            name=j.getString("name");
            brush=j.getInt("brush");
            if (!PenProfile.isPen(brush)) throw new JSONException("Invalid pen type");
            profile=PenProfile.defaults(brush,true);
            profile.color=j.getInt("color");
            profile.width=(float)j.getDouble("width");
            profile.smoothing=(float)j.getDouble("smoothing");
            profile.sensitivity=(float)j.getDouble("sensitivity");
            profile.pressure=j.getBoolean("pressure");
            profile.nibAngle=(float)j.optDouble("nibAngle",profile.nibAngle);
            profile.square=j.optBoolean("square",true);
            profile.behind=j.optBoolean("behind",false);
            profile.tilt=j.optBoolean("tilt",true);
            hasSmartHold=j.has("smartHold");
            profile.smartHold=j.optBoolean("smartHold",true);
        }

        JSONObject json() throws JSONException {
            JSONObject j=new JSONObject().put("name",name).put("brush",brush)
                    .put("color",profile.color).put("width",profile.width)
                    .put("smoothing",profile.smoothing).put("sensitivity",profile.sensitivity)
                    .put("pressure",profile.pressure).put("nibAngle",profile.nibAngle)
                    .put("square",profile.square).put("behind",profile.behind)
                    .put("tilt",profile.tilt);
            if (hasSmartHold) j.put("smartHold",profile.smartHold);
            return j;
        }

        void apply(PenProfile target) {
            target.brush=brush;target.color=profile.color;target.width=profile.width;
            target.smoothing=profile.smoothing;target.sensitivity=profile.sensitivity;
            target.pressure=profile.pressure;target.nibAngle=profile.nibAngle;
            target.square=profile.square;target.behind=profile.behind;target.tilt=profile.tilt;
            if (hasSmartHold) target.smartHold=profile.smartHold;
        }
    }

    static ArrayList<Preset> load(SharedPreferences prefs) {
        ArrayList<Preset> list=new ArrayList<>();
        try {
            JSONArray stored=new JSONArray(prefs.getString("namedPenPresets","[]"));
            for(int i=0;i<stored.length();i++){
                JSONObject item=stored.optJSONObject(i);
                if(item!=null&&PenProfile.isPen(item.optInt("brush",-1)))list.add(new Preset(item));
            }
        }catch(JSONException ignored){}
        return list;
    }

    static void save(SharedPreferences prefs,ArrayList<Preset> list) throws JSONException {
        JSONArray data=new JSONArray();
        for(Preset preset:list)data.put(preset.json());
        prefs.edit().putString("namedPenPresets",data.toString()).apply();
    }
}

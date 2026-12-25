package com.inkora.app;

import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Ordered, coalesced per-document writes. The main thread never waits during navigation. */
final class Autosave {
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final File directory;
    private final Consumer<Exception> error;
    private final LinkedHashMap<String,java.util.function.Supplier<Notebook>> pending=new LinkedHashMap<>();
    private final LinkedHashMap<String,Notebook> writes=new LinkedHashMap<>();
    java.util.function.BiConsumer<String,Integer> status=(id,state)->{};
    private boolean draining,closed;
    private Future<?> last;
    private final Runnable dispatch=this::persistPending;
    Autosave(File directory,Consumer<Exception> error){this.directory=directory;this.error=error;}
    void queue(Notebook snapshot){queue(snapshot.id,()->snapshot);}
    void queue(String id,java.util.function.Supplier<Notebook> snapshot){
        if(closed)return;
        boolean first=pending.isEmpty();
        if(!pending.containsKey(id))status.accept(id,0);
        pending.put(id,snapshot);
        if(first)handler.postDelayed(dispatch,350);
    }
    void persistPending(){handler.removeCallbacks(dispatch);if(pending.isEmpty())return;LinkedHashMap<String,Notebook> batch=new LinkedHashMap<>();
        android.os.Trace.beginSection("INKORA prepare save batch");
        try{pending.forEach((id,snapshot)->batch.put(id,snapshot.get()));}
        finally{android.os.Trace.endSection();}
        pending.clear();
        synchronized(writes){writes.putAll(batch);if(!draining){draining=true;last=worker.submit(this::drain);}}}
    private void drain(){while(true){Notebook n;synchronized(writes){if(writes.isEmpty()){draining=false;return;}String id=writes.keySet().iterator().next();n=writes.remove(id);}try{n.save(directory);done(n.id,1);}catch(Exception e){done(n.id,2);handler.post(()->{if(!closed)error.accept(e);});}}}
    private void done(String id,int result){
        handler.post(()->{if(closed||pending.containsKey(id))return;
            synchronized(writes){if(writes.containsKey(id))return;}
            status.accept(id,result);
        });
    }
    void afterWrites(Runnable work){if(closed)return;persistPending();worker.execute(work);}
    void flush(Notebook snapshot)throws Exception{queue(snapshot);persistPending();Future<?> barrier=worker.submit(()->{});barrier.get();} 
    void close(){close(()->{});}void close(Runnable after){if(closed)return;persistPending();closed=true;handler.removeCallbacks(dispatch);worker.execute(after);worker.shutdown();}
}

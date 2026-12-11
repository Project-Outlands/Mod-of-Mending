package top.outlands.mod_of_mending.compat.mixin.prelude;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventCompatProbe;
import net.minecraftforge.fml.common.eventhandler.IEventListener;
import net.minecraftforge.fml.common.eventhandler.ListenerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import st.evening.mc.prelude.api.registration.EventListenerRegistrar;
import st.evening.mc.prelude.api.registration.RegistrationHolder;

import java.lang.reflect.InvocationTargetException;

@Mixin(EventListenerRegistrar.class)
public class EventListenerRegistrarMixin {
    @Shadow
    @Final
    private int busId;

    @Inject(
            method = "register",
            at = @At(
                value = "INVOKE",
                target = "Lst/evening/mc/prelude/api/registration/EventListenerRegistrar$Entry;getEventType()Ljava/lang/Class;"),
            cancellable = true)
    private void takeover(
            EventListenerRegistrar.Entry entry,
            CallbackInfoReturnable<RegistrationHolder> cir,
            @Local IEventListener underlyingListener) {
        ListenerList list;
        try {
            list = ((Event) entry.getEventType().getConstructor().newInstance()).getListenerList();
        } catch (NoSuchMethodException
                | InvocationTargetException
                | InstantiationException
                | IllegalAccessException _) {
            list = EventCompatProbe.listenerList(entry.getEventType());
        }
        list.register(this.busId, entry.getPriority(), underlyingListener);
        cir.setReturnValue(new RegistrationHolder.Immediate(entry.getListener()));
    }
}

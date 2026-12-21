//-------------------------- MAIN ----------------------------//
//  Filename	:	FieldMessageListener.java
//  Purpose		:	Shows the validation message of a field at the top of the page when the page has no message tag for it.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.PhaseEvent;
import jakarta.faces.event.PhaseId;
import jakarta.faces.event.PhaseListener;
import java.util.*;

/** The template only prints global messages. A field error without its own h:message would be lost, so it is repeated as a global one. */
public class FieldMessageListener implements PhaseListener {
    @Override public PhaseId getPhaseId() { return PhaseId.RENDER_RESPONSE; }
    @Override public void afterPhase(PhaseEvent event) { }

    @Override public void beforePhase(PhaseEvent event) {
        FacesContext fc = event.getFacesContext();
        if (fc.getViewRoot() == null) return;
        for (FacesMessage m : fc.getMessageList()) translate(m);
        List<String> fields = new ArrayList<>();
        fc.getClientIdsWithMessages().forEachRemaining(id -> { if (id != null) fields.add(id); });
        if (fields.isEmpty()) return;
        Set<String> shown = new HashSet<>();
        collect(fc.getViewRoot(), fc, shown);
        Set<String> texts = new LinkedHashSet<>();
        for (String id : fields)
            if (!shown.contains(plain(id))) for (FacesMessage m : fc.getMessageList(id)) texts.add(m.getSummary() == null || m.getSummary().isBlank() ? m.getDetail() : m.getSummary());
        for (String t : texts) fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, t, null));
    }

    /** Entity rules and page validators give English texts; the standard messages of JSF are replaced with simple ones. */
    private static void translate(FacesMessage m) {
        String s = m.getSummary();
        if (s == null) return;
        if (s.contains("Value is required")) s = "This field is required";
        else if (s.contains("must be a number")) s = "Must be a number";
        String shown = Lang.t(s);
        if (!shown.equals(m.getSummary())) { m.setSummary(shown); m.setDetail(shown); }
    }

    private static void collect(UIComponent c, FacesContext fc, Set<String> shown) {
        if (c instanceof UIMessage m && m.getFor() != null) {
            UIComponent target = m.findComponent(m.getFor());
            if (target != null) shown.add(plain(target.getClientId(fc)));
        }
        for (Iterator<UIComponent> i = c.getFacetsAndChildren(); i.hasNext();) collect(i.next(), fc, shown);
    }
    /** Client id without the row numbers of a table. */
    private static String plain(String id) { return id.replaceAll(":\\d+(?=:)", ""); }
}

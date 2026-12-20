import teavmfans.ts2jso.patch.*;

public final class Patch implements LibraryPatch {
    @Override
    public void apply(Patcher p) {
        // Outside its own files yjs calls them Y.Map, Y.Array, Y.Text. In Java these are the names of other classes.
        for (var type : new String[] {"YArray", "YMap", "YText", "YXmlElement", "YXmlFragment", "YXmlHook", "YXmlText"}) p.type(type).javaName(type);

        p.type("Doc").events("DocEvents", "on", "once", "off");
        p.type("UndoManager").events("UndoManagerEVENTS", "on", "once", "off");
        p.member("AbstractType.unobserve").sameCallbacksAs("observe");
        p.member("AbstractType.unobserveDeep").sameCallbacksAs("observeDeep");

        p.wholeNumbers();
        // Client ids are random numbers up to 2^32, which an int cannot hold; lastChange is a time.
        for (var member : new String[] {"Doc.clientID", "ID.client", "ID.new", "(module).createID", "(module).getState", "GC.getMissing", "Item.getMissing", "Skip.getMissing",
                "PermanentUserData.getUserByClientId", "PermanentUserData.setUserMapping", "UndoManager.lastChange",
                "UpdateDecoderV1.readClient", "UpdateDecoderV2.readClient", "UpdateEncoderV1.writeClient", "UpdateEncoderV2.writeClient"}) p.member(member).fractions();

        // A bound key stands for the name of an attribute, and attributes are text.
        p.member("YXmlElement.getAttribute").type("(attributeName: string) => string | undefined");
        p.member("YXmlElement.setAttribute").type("(attributeName: string, attributeValue: string) => void");
        p.member("YXmlElement.getAttributes").type("(snapshot?: Snapshot) => { [name: string]: string }");

        p.type("YXmlElement").accept("its type parameter is the list of its attributes, see getAttribute");
        for (var type : new String[] {"YText", "YXmlFragment"}) p.member(type + ".toJSON").skip("the same text as toString()").accept("not missed");

        p.member("ObservableV2.emit").type("(name: string, args: any[]) => void");
        for (var m : new String[] {"on", "once", "off"}) p.member("ObservableV2." + m).accept("Doc has typed ones: onUpdate(listener)");
        for (var t : new String[] {"ObservableV2", "Doc", "UndoManager", "AbstractConnector"}) p.type(t).accept("the events are a type parameter of the base class");
        p.member("Doc.get").accept("the class given decides what comes back; getText, getMap and the others say it");
    }
}

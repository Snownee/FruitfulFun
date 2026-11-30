package snownee.fruits.duck;

public interface FFGamePacketListener {
	/**
	 * Marks the connection as client-loaded. Fresh connections start with a 60-tick load grace period,
	 * which is normally finished by the client's loaded packet. Fake players never send it, and they are
	 * not ticked either, so their interactions are ignored until this is called explicitly.
	 */
	void fruits$markClientLoaded();
}

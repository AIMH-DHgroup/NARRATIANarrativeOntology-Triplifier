package narra.triplifier.resource;

public class PhysicalObject extends Entity {

	public PhysicalObject() {
		this("object");
	}

	public PhysicalObject(String type) {
		this.type = Entity.normalizeType(type);
	}
}

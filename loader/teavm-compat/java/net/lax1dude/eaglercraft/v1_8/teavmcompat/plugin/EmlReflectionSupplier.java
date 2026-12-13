package net.lax1dude.eaglercraft.v1_8.teavmcompat.plugin;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.teavm.classlib.ReflectionContext;
import org.teavm.classlib.ReflectionSupplier;
import org.teavm.model.ClassReader;
import org.teavm.model.FieldReader;
import org.teavm.model.MethodDescriptor;
import org.teavm.model.MethodReader;

/**
 * Added by eagler-modloader: fields and constructors of classes mods use for reflection, plus methods
 * only for classes that mod bytecode uses with reflective method APIs (eml-reflect.txt, written by the weave).
 */
public class EmlReflectionSupplier implements ReflectionSupplier {
	private Set<String> classes;
	private Set<String> namedClasses;
	private Set<String> methodClasses;

	private synchronized Set<String> classes(ReflectionContext context) {
		if (classes == null) {
			classes = new HashSet<>();
			namedClasses = new HashSet<>();
			methodClasses = new HashSet<>();
			try (InputStream in = context.getClassLoader().getResourceAsStream("eml-reflect.txt")) {
				if (in != null) {
					for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
						if (line.startsWith("C ")) classes.add(line.substring(2).trim());
						if (line.startsWith("N ")) namedClasses.add(line.substring(2).trim());
						if (line.startsWith("M ")) methodClasses.add(line.substring(2).trim());
					}
				}
			} catch (Exception e) {
				System.err.println("[eagler-modloader] could not read eml-reflect.txt: " + e);
			}
			System.out.println("[eagler-modloader] reflection: fields and constructors of " + classes.size() + " mod classes kept available to reflection");
		}
		return classes;
	}

	private boolean reflectionVisible(ReflectionContext context, String className) {
		classes(context);
		return classes.contains(className) || namedClasses.contains(className);
	}

	@Override
	public Collection<String> getAccessibleFields(ReflectionContext context, String className) {
		if (!reflectionVisible(context, className)) return Collections.emptyList();
		ClassReader cls = context.getClassSource().get(className);
		if (cls == null) return Collections.emptyList();
		List<String> out = new ArrayList<>();
		for (FieldReader f : cls.getFields()) out.add(f.getName());
		return out;
	}

	@Override
	public Collection<MethodDescriptor> getAccessibleMethods(ReflectionContext context, String className) {
		if (!reflectionVisible(context, className)) return Collections.emptyList();
		ClassReader cls = context.getClassSource().get(className);
		if (cls == null) return Collections.emptyList();
		List<MethodDescriptor> out = new ArrayList<>();
		boolean includeMethods = methodClasses.contains(className);
		for (MethodReader m : cls.getMethods()) {
			if (includeMethods || m.getName().equals("<init>")) out.add(m.getDescriptor());
		}
		return out;
	}

	/** Lets Class.forName find them (see EmlHooks.reflectionRoots); listed up front so it covers all of them. */
	@Override
	public Collection<String> getClassesFoundByName(ReflectionContext context) {
		List<String> out = new ArrayList<>();
		classes(context);
		Set<String> found = new HashSet<>(classes);
		found.addAll(namedClasses);
		for (String c : found) if (context.getClassSource().get(c) != null) out.add(c);
		return out;
	}

	/** Lets Class.forName find them (see EmlHooks.reflectionRoots). */
	@Override
	public boolean isClassFoundByName(ReflectionContext context, String name) {
		classes(context);
		return classes.contains(name) || namedClasses.contains(name);
	}
}

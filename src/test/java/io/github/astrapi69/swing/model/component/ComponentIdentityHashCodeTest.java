/**
 * The MIT License
 *
 * Copyright (C) 2026 Asterios Raptis
 *
 * Permission is hereby granted, free of charge, to any person obtaining
 * a copy of this software and associated documentation files (the
 * "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish,
 * distribute, sublicense, and/or sell copies of the Software, and to
 * permit persons to whom the Software is furnished to do so, subject to
 * the following conditions:
 *
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
 * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package io.github.astrapi69.swing.model.component;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import javax.swing.GroupLayout;
import javax.swing.JPanel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests that the model backed components use the identity equality and the identity hash code of
 * {@link Object}, as {@link java.awt.Component} and {@link javax.swing.JComponent} do. Swing and
 * AWT keep components as keys of hash based maps ({@link GroupLayout} in its component infos), and
 * the contract of {@link Object#hashCode()} asks that the hash code stays the same while the object
 * is in such a map. A hash code over the state of the component breaks that as soon as the user
 * types.
 */
public class ComponentIdentityHashCodeTest
{

	/**
	 * The components that carried a generated equals and hash code before
	 *
	 * @return the classes
	 */
	static Stream<Class<?>> components()
	{
		return Stream.of(JMBigDecimalTextField.class, JMBigIntegerTextField.class, JMCheckBox.class,
			JMColorButton.class, JMComboBox.class, JMDateSpinner.class, JMDoubleTextField.class,
			JMFileField.class, JMFloatTextField.class, JMFormattedTextField.class,
			JMGenericTextField.class, JMIntegerTextField.class, JMLabel.class, JMList.class,
			JMLongTextField.class, JMPasswordField.class, JMProgressBar.class, JMRadioButton.class,
			JMSlider.class, JMStringTextField.class, JMTextArea.class, JMTextField.class,
			JMToggleButton.class);
	}

	/**
	 * Tests that every component inherits the hash code of {@link Object}
	 *
	 * @param componentClass
	 *            the component class
	 * @throws NoSuchMethodException
	 *             is thrown if the method cannot be found
	 */
	@ParameterizedTest(name = "{0} inherits hashCode")
	@MethodSource("components")
	public void testHashCodeIsInherited(final Class<?> componentClass) throws NoSuchMethodException
	{
		assertEquals(Object.class, componentClass.getMethod("hashCode").getDeclaringClass());
	}

	/**
	 * Tests that every component inherits the equals method of {@link Object}
	 *
	 * @param componentClass
	 *            the component class
	 * @throws NoSuchMethodException
	 *             is thrown if the method cannot be found
	 */
	@ParameterizedTest(name = "{0} inherits equals")
	@MethodSource("components")
	public void testEqualsIsInherited(final Class<?> componentClass) throws NoSuchMethodException
	{
		assertEquals(Object.class,
			componentClass.getMethod("equals", Object.class).getDeclaringClass());
	}

	/**
	 * Tests that the hash code of a password field stays the same when its text changes
	 */
	@Test
	public void testHashCodeOfPasswordFieldStaysAfterTyping()
	{
		JMPasswordField passwordField = new JMPasswordField();
		int hashCodeBefore = passwordField.hashCode();

		passwordField.setText("typed");

		assertEquals(hashCodeBefore, passwordField.hashCode());
	}

	/**
	 * Tests that a text field and a check box stay findable in a hash map after their state changed
	 */
	@Test
	public void testComponentsAreFoundInHashMapAfterStateChange()
	{
		JMTextField textField = new JMTextField();
		JMCheckBox checkBox = new JMCheckBox();
		Map<Object, String> map = new HashMap<>();
		map.put(textField, "text");
		map.put(checkBox, "check");

		textField.setText("typed");
		checkBox.setSelected(true);

		assertEquals("text", map.get(textField));
		assertEquals("check", map.get(checkBox));
	}

	/**
	 * Tests that two components with the same state are different keys
	 */
	@Test
	public void testComponentsWithTheSameStateAreNotEqual()
	{
		JMTextField first = new JMTextField("same");
		JMTextField second = new JMTextField("same");

		assertNotEquals(first, second);
	}

	/**
	 * Tests that a group layout holding a password field lays out after the text changed
	 */
	@Test
	public void testGroupLayoutLaysOutAfterTyping()
	{
		JPanel panel = new JPanel();
		GroupLayout layout = new GroupLayout(panel);
		panel.setLayout(layout);
		JMPasswordField passwordField = new JMPasswordField();
		panel.add(passwordField);
		layout.setHorizontalGroup(layout.createParallelGroup().addComponent(passwordField));
		layout.setVerticalGroup(layout.createSequentialGroup().addComponent(passwordField));

		passwordField.setText("typed");

		assertDoesNotThrow(() -> layout.layoutContainer(panel));
		assertDoesNotThrow(() -> layout.preferredLayoutSize(panel));
	}
}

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import javax.swing.GroupLayout;
import javax.swing.JPanel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Pins how the model backed components behave as keys of a hash based map. Swing and AWT keep
 * components in such maps ({@link GroupLayout} in its component infos), so the hash code of a
 * component must not follow its state. This test pins the behavior of today: the hash code follows
 * the state, because the components carry a generated hash code over their fields.
 */
public class ComponentIdentityHashCodePinTest
{

	/**
	 * The components that carry a generated equals and hash code today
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
	 * Pins that every component declares its own hash code instead of inheriting the one of
	 * {@link Object}
	 *
	 * @param componentClass
	 *            the component class
	 * @throws NoSuchMethodException
	 *             is thrown if the method cannot be found
	 */
	@ParameterizedTest(name = "{0} declares its own hashCode")
	@MethodSource("components")
	public void testHashCodeIsDeclaredByTheComponent(final Class<?> componentClass)
		throws NoSuchMethodException
	{
		assertEquals(componentClass, componentClass.getMethod("hashCode").getDeclaringClass());
	}

	/**
	 * Pins that the hash code of a password field follows its text
	 */
	@Test
	public void testHashCodeOfPasswordFieldFollowsText()
	{
		JMPasswordField passwordField = new JMPasswordField();
		int hashCodeBefore = passwordField.hashCode();

		passwordField.setText("typed");

		assertNotEquals(hashCodeBefore, passwordField.hashCode());
	}

	/**
	 * Pins that a password field is lost in a hash map after its text changed
	 */
	@Test
	public void testPasswordFieldIsLostInHashMapAfterTyping()
	{
		JMPasswordField passwordField = new JMPasswordField();
		Map<Object, String> map = new HashMap<>();
		map.put(passwordField, "field");

		passwordField.setText("typed");

		assertNull(map.get(passwordField));
	}

	/**
	 * Pins that a group layout holding a password field cannot lay out after the text changed
	 */
	@Test
	public void testGroupLayoutBreaksAfterTyping()
	{
		JPanel panel = new JPanel();
		GroupLayout layout = new GroupLayout(panel);
		panel.setLayout(layout);
		JMPasswordField passwordField = new JMPasswordField();
		panel.add(passwordField);
		layout.setHorizontalGroup(layout.createParallelGroup().addComponent(passwordField));
		layout.setVerticalGroup(layout.createSequentialGroup().addComponent(passwordField));

		passwordField.setText("typed");

		assertThrows(NullPointerException.class, () -> layout.layoutContainer(panel));
	}
}

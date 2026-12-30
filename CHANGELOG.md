## Change log
----------------------

Version 1.5-SNAPSHOT
-------------

FIXED:

- an application on the module path starts without Lombok: the module descriptor required it at run time, although it
  is needed at compile time only and no POM names it

CHANGED:

- update of gradle to new version 9.9.4
- update of gradle plugins: own-display and test-results-complete to version 1.1, version-catalog-update to 1.1.3; the
  API comparison runs on japicmp 1.1.0
- update of dependency swing-base-components to version 5.3.1
- update of test dependency miglayout-swing to version 11.5.3
- the javadoc jar holds no web fonts any more, which made it about 4 MB larger; the pages use the fonts of the system

Version 1.4
-------------

The model backed components keep the identity of `Object` for `equals` and `hashCode`, so Swing's layouts no longer
lose them after the user types; swing-base-components moves to 5.3.

NOTE:

- 1.3 was tagged (RELEASE-1.3, 2026-08-24) but never appeared on Maven Central and has no GitHub release: Central
  serves 1, 1.1 and 1.2. 1.4 is the first release after 1.2 that a consumer can resolve, and it holds what the 1.3
  entry below describes as well.

ADDED:

- new method getSelectedObject in class JMComboBox, from develop, where it was since 2024 and never released

CHANGED:

- the runtime dependency swing-base-components is 5.3 instead of 5.1 (5.2.1 in #23, 5.3 in #31): its base frames,
  windows, dialogs and panels keep the identity `equals` and `hashCode` of `Object`, its option dialog opens over its
  parent, and it brings jobj-core 10.0 and silly-collection 30.0 to the runtime class path
- test dependency silly-collection raised to 30.0 (#24); tests only
- the build compares the public API with the last release on Maven Central, 1.2, by japicmp
  (`gradle/api-compatibility.gradle`): a minor or patch release fails on a binary or source incompatible change unless
  `gradle/api-compatibility-exclusions.gradle` documents it with its reason and issue (#30)
- a pre-commit hook refuses a commit whose files Spotless would format, as in the other repositories of the family:
  `.githooks/pre-commit` runs `scripts/check-formatting.sh`, active after `git config core.hooksPath .githooks`;
  `.sdkmanrc` names the JDK the build runs on, Temurin 25.0.5+8 (#1)
- the two UI tests with an AssertJ-Swing `FrameFixture` release its screen lock in `@AfterEach`, so one failing UI
  test no longer hangs the suite (#2); tests only

REMOVED:

- the protected `canEqual(Object)` that Lombok generated for the 23 `JM*` components is gone with their value equality
  (#28). Removing it is binary incompatible for a class that calls it; no consumer of the family does (the three
  consumers on the family's list, 1264 Java files, 0 references), so this stays a minor, with the 23 removals
  documented as accepted in `gradle/api-compatibility-exclusions.gradle`

FIXED:

- the model backed components (`JMPasswordField`, `JMTextField`, `JMCheckBox` and the other `JM*` classes, 23 in all)
  keep the identity `equals` and `hashCode` of `Object`: their hash code no longer follows their state, so `GroupLayout`
  and the other hash-based structures of Swing no longer lose them after the user types (#29); found in an application
  whose sign-in dialog's layout threw on it

Version 1.3
-------------

CHANGED:

- update to jdk version 25

Version 1.2
-------------

ADDED:

- new component JMRadioButton with a boolean property model binding
- new component JMRadioButtonGroup that binds a group of radio buttons to a single typed property model
- new component JMToggleButton with a boolean property model binding
- new component JMSlider with an integer property model binding
- new JMGenericTextField subclasses JMDoubleTextField, JMFloatTextField and JMLongTextField
- new component JMList with a property model for the selected value and a model for all selected values
- new component JMFileField, a composite of text field and browse button with a File property model binding
- new component JMDateSpinner with a Date property model binding
- new component JMProgressBar with an integer property model binding
- new component JMColorButton that opens a JColorChooser dialog and binds the selected color to a Color property model
- new headless model binding unit tests and demo classes for the new components
- new Makefile with build, test, release and publish targets
- new license header file src/main/resources/license-header.txt for the spotless licenseHeaderFile step
- new headless unit tests for the model binding of JMComboBox, JMTextField, JMCheckBox, JMBigDecimalTextField and JMBigIntegerTextField that also run in CI
- new publishing repository configuration for the Central Portal (releases over the OSSRH staging API, snapshots to central.sonatype.com) with credentials from CENTRAL_USERNAME/CENTRAL_PASSWORD or the gradle properties centralUsername/centralPassword
- new gradle file tagging.gradle with the tagRelease task based on a plain git Exec task

FIXED:

- JMCheckBox threw a RuntimeException on every selection change because the PropertyModel expression 'model.selected' could not resolve the inherited getModel method; the property model is now a BaseModel that is synchronized in the item listener
- the javadoc task excluded all classes and produced an empty javadoc jar
- the assertj-swing robot tests killed the test JVM through the CloseWindow adapter (System.exit on windowClosed), so gradle reported them as skipped; the adapter was removed from the tests and the FrameFixture is now released with cleanUp, so the robot tests really run and pass on any display including Xvfb

CHANGED:

- interactive demo classes renamed from *Test to *Demo so that only real unit tests are discovered by the test engine
- removed unused test dependencies commons-text, gradle-migration-data, silly-io, file-worker and meanbean
- removed the grgit gradle plugin; the tagRelease task now uses a plain git Exec task, so the gradle configuration cache works without workarounds
- new gradle plugin org.gradle.toolchains.foojay-resolver-convention in version 1.0.0 for automatic JDK provisioning
- Makefile no longer hardcodes JAVA_HOME
- github-actions workflow: removed obsolete ossrh secrets, updated setup-gradle to v4 and codecov-action to v5
- github-actions workflow runs the build under Xvfb, so the assertj-swing robot tests are executed in CI instead of being skipped
- removed obsolete HELP.md template file

- migrate publishing to Central Portal (snapshots to central.sonatype.com, signing with in-memory GPG keys from environment variables)
- update gradle to new version 9.7.0
- remove of license-gradle-plugin, license headers are now managed by the spotless licenseHeaderFile step
- update of gradle-plugin dependency 'io.freefair.lombok' to new version 9.5.0
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new version 8.10.0
- update of gradle-plugin dependency of io.github.ben-manes.versions to new version 0.61.0
- update of gradle-plugin dependency 'org.ajoberstar.grgit' to new version 5.3.3
- update of gradle-plugin dependency 'nl.littlerobots.version-catalog-update' to new version 1.1.1
- update of dependency lombok to new version 1.18.46
- update of dependency swing-base-components to new major version 5.1
- update of dependency model-data to new patch version 3.2.1 that provides jdk-serializable-functional with the api scope, so the temporary explicit test dependency workaround was removed again
- update of test dependency silly-bean to new major version 3.0
- signing falls back to the local gpg command when the GPG_PRIVATE_KEY and GPG_PASSPHRASE environment variables are not set
- update of dependency menu-action to new major version 4.1
- update of test dependency awt-extensions to new major version 2.0
- update of test dependency file-worker to new version 19.0
- update of test dependency silly-collection to new version 28.1
- update of test dependency silly-io to new version 3.6
- update of test dependency miglayout-swing to new version 11.4.3
- update of test dependency junit-jupiter to new major version 6.1.3
- dependencies are now organized in bundles in the version catalog

Version 1.1
-------------

ADDED:

- new JMGenericTextField with data type BigInteger
- new JMGenericTextField with data type BigDecimal
- new libs.versions.toml file for new automatic catalog versions update

CHANGED:

- update gradle to new version 8.9
- update of dependency lombok to new version 1.18.34
- update gradle-plugin dependency of com.github.ben-manes:gradle-versions-plugin to new version 0.51.0
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new minor version 7.0.0.BETA1
- update of test dependency junit-jupiter-api to new version 5.11.0-M1
- all component class implement all constructors from super class for compatibility
- improve of javadoc

Version 1
-------------
*
*ADDED:

- new CHANGELOG.md file created

Notable links:
[keep a changelog](http://keepachangelog.com/en/1.0.0/) Don’t let your friends dump git logs into changelogs

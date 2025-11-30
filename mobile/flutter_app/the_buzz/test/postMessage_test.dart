
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:the_buzz/main.dart';

void main() {
  group('New Message Form', () {
    testWidgets('Exists', (WidgetTester tester) async {
      // Build our app and trigger a frame.
      await tester.pumpWidget(const MyApp());

      //Verify that button to new message screen exists
      expect(find.byKey(const Key('NewMSGButton')), findsOneWidget);

      //Go to new message screen
      await tester.tap(find.byIcon(Icons.post_add));
      await tester.pumpAndSettle();

      // Verify that the form and button exists
      expect(find.text('Cancel'), findsOneWidget);
      expect(find.text('Submit'), findsOneWidget);
      expect(find.byKey(const Key('Form')), findsOneWidget);
    });
    
    testWidgets('is initially empty', (WidgetTester tester) async {
      // Build our app and trigger a frame.
      await tester.pumpWidget(const MyApp());
      //Go to new message screen
      await tester.tap(find.byIcon(Icons.post_add));
      await tester.pumpAndSettle();

      //Verify that the hint message is initially displayed
      expect(find.text('Enter your message'), findsOneWidget);
      expect(find.text('Test Message'), findsNothing);

      //Insert the message
      await tester.enterText(find.byKey(const Key('Form')), 'Test Message');

      //Verify that the inserted message is now shown
      expect(find.text('Test Message'), findsOneWidget);
    });

    testWidgets('Exits on Cancel', (WidgetTester tester) async {
      // Build our app and trigger a frame.
      await tester.pumpWidget(const MyApp());
      expect(find.byKey(const Key('Form')), findsNothing);
      //Go to new message screen
      await tester.tap(find.byIcon(Icons.post_add));
      await tester.pumpAndSettle();
      expect(find.byKey(const Key('Form')), findsOneWidget);
      await tester.tap(find.text('Cancel'));
      await tester.pumpAndSettle();
      expect(find.byKey(const Key('Form')), findsNothing);
    });
  });
}

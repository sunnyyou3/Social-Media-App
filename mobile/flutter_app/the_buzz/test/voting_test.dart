
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:the_buzz/main.dart';

void main() {
  //TODO: Fake a idea card
  group('Upvotes and Downvotes', () {
    testWidgets('Exists', (WidgetTester tester) async {
      // Build our app and trigger a frame.
      await tester.pumpWidget(const MyApp());

      //Verify that upvote and downvote exists
      expect(find.byKey(const Key('Upvote')), findsOneWidget);
      expect(find.byKey(const Key('Downvote')), findsOneWidget);
    });

    testWidgets('is initially black', (WidgetTester tester) async {
      // Build our app and trigger a frame.
      await tester.pumpWidget(const MyApp());

      expect((find.byIcon(Icons.arrow_upward_sharp) as Icon).color, Colors.black);
      expect((find.byIcon(Icons.arrow_downward_sharp) as Icon).color, Colors.black);
    });

    testWidgets('Changes color correctly', (WidgetTester tester) async {
      // Build our app and trigger a frame.
      await tester.pumpWidget(const MyApp());
      expect((find.byIcon(Icons.arrow_upward_sharp) as Icon).color, Colors.black);
      expect((find.byIcon(Icons.arrow_downward_sharp) as Icon).color, Colors.black);


      await tester.tap(find.byIcon(Icons.arrow_upward_sharp));
      await tester.pump();
      expect((find.byIcon(Icons.arrow_upward_sharp) as Icon).color, Colors.red);
      expect((find.byIcon(Icons.arrow_downward_sharp) as Icon).color, Colors.black);

      await tester.tap(find.byIcon(Icons.arrow_upward_sharp));
      await tester.pump();

      expect((find.byIcon(Icons.arrow_upward_sharp) as Icon).color, Colors.black);
      expect((find.byIcon(Icons.arrow_downward_sharp) as Icon).color, Colors.black);

      await tester.tap(find.byIcon(Icons.arrow_upward_sharp));
      await tester.tap(find.byIcon(Icons.arrow_downward_sharp));
      await tester.pump();

      expect((find.byIcon(Icons.arrow_upward_sharp) as Icon).color, Colors.black);
      expect((find.byIcon(Icons.arrow_downward_sharp) as Icon).color, Colors.blue);
    });
  });
}
